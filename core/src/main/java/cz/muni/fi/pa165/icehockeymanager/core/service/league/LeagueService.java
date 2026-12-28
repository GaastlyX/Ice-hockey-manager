package cz.muni.fi.pa165.icehockeymanager.core.service.league;

import cz.muni.fi.pa165.icehockeymanager.common.event.LeagueFinishedEvent;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.Match;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import java.time.LocalDate;
import cz.muni.fi.pa165.icehockeymanager.core.repository.league.LeagueRepository;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.LeagueSettings;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.LeagueState;
import cz.muni.fi.pa165.icehockeymanager.core.dto.league.LeagueStandingDto;
import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.core.messaging.CoreEventPublisher;
import cz.muni.fi.pa165.icehockeymanager.core.service.match.MatchService;
import cz.muni.fi.pa165.icehockeymanager.core.service.team.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class LeagueService {

    private final LeagueRepository leagueRepository;
    private final MatchService matchService;
    private final TeamService teamService;
    private final CoreEventPublisher eventPublisher;

    public League createLeague(String name, LeagueSettings settings) {

        boolean exists = leagueRepository.existsByLeagueStateIn(
                List.of(LeagueState.PENDING, LeagueState.ACTIVE)
        );

        if (exists) {
            throw new BadRequestException("Cannot create league: a PENDING or ACTIVE league already exists");
        }

        League league = League.builder()
                .name(name)
                .settings(settings)
                .leagueState(LeagueState.PENDING)
                .build();

        return leagueRepository.save(league);
    }

    public League updateLeague(Long leagueId, String name, LeagueSettings patch) {

        League league = leagueRepository.findById(leagueId)
                .orElseThrow(() -> new NotFoundException("League not found"));

        if (league.getLeagueState() != LeagueState.PENDING) {
            throw new BadRequestException("League can only be updated in PENDING state");
        }

        if (name != null) {
            league.setName(name);
        }

        LeagueSettings settings = league.getSettings();
        if (settings == null) {
            settings = new LeagueSettings();
        }

        if (patch.getSalaryCap() != null) {
            settings.setSalaryCap(patch.getSalaryCap());
        }

        if (patch.getMinRosterSize() != null) {
            settings.setMinRosterSize(patch.getMinRosterSize());
        }

        if (patch.getMaxRosterSize() != null) {
            settings.setMaxRosterSize(patch.getMaxRosterSize());
        }

        if (patch.getTransferWindowStart() != null) {
            settings.setTransferWindowStart(patch.getTransferWindowStart());
        }

        if (patch.getTransferWindowEnd() != null) {
            settings.setTransferWindowEnd(patch.getTransferWindowEnd());
        }

        league.setSettings(settings);

        return leagueRepository.save(league);
    }


    public League getLeagueById(Long id) {
        return leagueRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("League not found"));
    }

    public League getActiveLeague() {
        return leagueRepository.findOneByLeagueState(LeagueState.ACTIVE)
                .orElseThrow(() -> new BadRequestException("No active league found"));
    }

    public League getLatestLeague() {
        return leagueRepository.findOneByLeagueState(LeagueState.ACTIVE)
                .or(leagueRepository::findFirstByOrderByIdDesc)
                .orElseThrow(() -> new NotFoundException("League not found"));
    }

    public Team enrollTeam(Long leagueId, UUID teamId) {
        League league = leagueRepository.findById(leagueId)
                .orElseThrow(() -> new NotFoundException("League not found"));

        if (league.getLeagueState() != LeagueState.PENDING) {
            throw new BadRequestException("Can only enroll teams in a PENDING league");
        }

        Team team = teamService.getTeamById(teamId);

        if (team.getLeague() != null) {
            throw new BadRequestException("Team is already enrolled in a league");
        }

        return teamService.enrollInLeague(teamId, league);
    }

    public League finishLeague() {
        League league = leagueRepository.findOneByLeagueState(LeagueState.ACTIVE)
                .orElseThrow(() -> new BadRequestException("No league in ACTIVE state found"));

        List<Team> teams = teamService.getTeamsByLeague(league.getId());
        List<UUID> teamIds = teams.stream().map(Team::getId).toList();

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        LeagueFinishedEvent event = new LeagueFinishedEvent(league.getId(), teamIds, now);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() { eventPublisher.publishLeagueFinished(event); }
            });
        } else {
            eventPublisher.publishLeagueFinished(event);
        }

        teamService.unenrollAllFromLeague(league.getId());

        league.setLeagueState(LeagueState.FINISHED);
        return leagueRepository.save(league);
    }

    public List<LeagueStandingDto> getStandings(Long leagueId) {

        League league = leagueRepository.findById(leagueId)
                .orElseThrow(() -> new NotFoundException("League not found"));

        List<Team> teams = teamService.getTeamsByLeague(leagueId);

        Map<UUID, TeamStats> statsMap = new HashMap<>();
        Map<UUID, String> teamNames = teams.stream()
                .collect(Collectors.toMap(Team::getId, Team::getName));
        for (Team team : teams) {
            statsMap.put(team.getId(), new TeamStats());
        }

        List<Match> matches = matchService.findAllByLeague(league.getId());

        for (Match match : matches) {
            if (match.getHomeTeamScore() == null || match.getAwayTeamScore() == null) {
                continue;
            }

            UUID homeId = match.getHomeTeam().getId();
            UUID awayId = match.getAwayTeam().getId();

            TeamStats homeStats = statsMap.get(homeId);
            TeamStats awayStats = statsMap.get(awayId);

            if (homeStats == null || awayStats == null) {
                continue;
            }

            int homeScore = match.getHomeTeamScore();
            int awayScore = match.getAwayTeamScore();

            homeStats.goalsScored += homeScore;
            homeStats.goalsConceded += awayScore;
            awayStats.goalsScored += awayScore;
            awayStats.goalsConceded += homeScore;

            if (homeScore > awayScore) {
                homeStats.wins++;
                awayStats.losses++;
            } else {
                awayStats.wins++;
                homeStats.losses++;
            }
        }

        List<LeagueStandingDto> sorted = statsMap.entrySet().stream()
                .map(entry -> {
                    TeamStats st = entry.getValue();
                    return new LeagueStandingDto(
                            entry.getKey(),
                            teamNames.get(entry.getKey()),
                            0,
                            st.wins,
                            st.losses,
                            st.wins * 2,
                            st.goalsScored,
                            st.goalsConceded
                    );
                })
                .sorted(Comparator
                        .comparingInt(LeagueStandingDto::points).reversed()
                        .thenComparingInt(s -> s.goalsScored() - s.goalsConceded())
                )
                .toList();

        List<LeagueStandingDto> result = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            LeagueStandingDto s = sorted.get(i);
            int position;
            if (i == 0) {
                position = 1;
            } else {
                LeagueStandingDto prev = sorted.get(i - 1);
                position = s.points() == prev.points() ? result.get(i - 1).position() : i + 1;
            }
            result.add(new LeagueStandingDto(
                    s.teamId(), s.teamName(), position,
                    s.wins(), s.losses(), s.points(), s.goalsScored(), s.goalsConceded()
            ));
        }
        return result;
    }

    private static class TeamStats {
        int wins = 0;
        int losses = 0;
        int goalsScored = 0;
        int goalsConceded = 0;
    }

    public League startLeague() {

        League league = leagueRepository.findOneByLeagueState(LeagueState.PENDING)
                .orElseThrow(() -> new BadRequestException("No league in PENDING state found"));

        validateLeagueBeforeStart(league);

        league.setLeagueState(LeagueState.ACTIVE);
        League saved = leagueRepository.save(league);

        List<Team> teams = teamService.getTeamsByLeague(saved.getId());
        matchService.scheduleLeague(saved, teams, LocalDate.now());

        return saved;
    }


    private void validateLeagueBeforeStart(League league) {

        List<Team> teams = teamService.getTeamsByLeague(league.getId());

        if (teams.size() < 2) {
            throw new BadRequestException("Not enough teams");
        }

        if (league.getSettings() == null) {
            throw new BadRequestException("League settings not configured");
        }

        if (league.getSettings().getMinRosterSize() > league.getSettings().getMaxRosterSize()) {
            throw new BadRequestException("Invalid roster size limits");
        }

        if (league.getSettings().getTransferWindowStart()
                .isAfter(league.getSettings().getTransferWindowEnd())) {
            throw new BadRequestException("Invalid transfer window");
        }

        int min = league.getSettings().getMinRosterSize();
        int max = league.getSettings().getMaxRosterSize();
        for (Team team : teams) {
            int rosterSize = teamService.getPlayersByTeam(team.getId()).size();
            if (rosterSize < min) {
                throw new BadRequestException(
                    "Team '" + team.getName() + "' has " + rosterSize + " players, minimum is " + min);
            }
            if (rosterSize > max) {
                throw new BadRequestException(
                    "Team '" + team.getName() + "' has " + rosterSize + " players, maximum is " + max);
            }
        }
    }

}
