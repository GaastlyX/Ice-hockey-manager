package cz.muni.fi.pa165.icehockeymanager.core.service.match;

import cz.muni.fi.pa165.icehockeymanager.common.event.MatchFinishedEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.PlayerStatLine;
import cz.muni.fi.pa165.icehockeymanager.common.event.MatchResultEvent;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.Match;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.MatchEndingType;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.messaging.CoreEventPublisher;
import cz.muni.fi.pa165.icehockeymanager.core.repository.match.MatchRepository;
import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final MatchSchedulerService schedulerService;
    private final MatchSimulatorService simulatorService;
    private final CoreEventPublisher eventPublisher;

    @Transactional
    public Match create(Match match) {
        validateMatch(match);
        return matchRepository.save(match);
    }

    @Transactional
    public Match update(UUID id, Match match) {
        validateMatch(match);
        Match existingMatch = matchRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Match with id " + id + " not found"));
        validateNotPlayed(existingMatch);

        existingMatch.setHomeTeam(match.getHomeTeam());
        existingMatch.setAwayTeam(match.getAwayTeam());
        existingMatch.setMatchDateTime(match.getMatchDateTime());

        return matchRepository.save(existingMatch);
    }


    @Transactional(readOnly = true)
    public Match findById(UUID id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Match with id " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<Match> findAllByLeague(Long leagueId) {

        return matchRepository.findByLeague_Id(leagueId);
    }

    @Transactional
    public Match finishMatch(UUID id, int homeScore, int awayScore, MatchEndingType endingType) {
        Match match = loadUnplayed(id);
        return applyResult(match, match.getHomeTeam(), match.getAwayTeam(), homeScore, awayScore, endingType, List.of());
    }

    @Transactional
    public Match simulateMatch(UUID id) {
        Match match = loadUnplayed(id);
        MatchSimulatorService.SimulationResult result = simulatorService.simulate(match.getHomeTeam().getId(), match.getAwayTeam().getId());
        return applyResult(match, match.getHomeTeam(), match.getAwayTeam(), result.homeScore(), result.awayScore(), result.endingType(), result.playerStats());
    }

    private Match loadUnplayed(UUID id) {
        Match match = matchRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Match with id " + id + " not found"));
        if (isPlayed(match)) {
            throw new BadRequestException("Match has already been played");
        }
        return match;
    }

    private Match applyResult(Match match, Team homeTeam, Team awayTeam, int homeScore, int awayScore, MatchEndingType endingType, List<PlayerStatLine> playerStats) {
        match.setHomeTeamScore(homeScore);
        match.setAwayTeamScore(awayScore);
        match.setMatchEndingType(endingType);
        Match saved = matchRepository.save(match);
        MatchFinishedEvent matchFinishedEvent = new MatchFinishedEvent(
                saved.getId(), saved.getHomeTeam().getId(), saved.getAwayTeam().getId(),
                saved.getLeague().getId(), homeScore, awayScore, OffsetDateTime.now(ZoneOffset.UTC), playerStats
        );
        MatchResultEvent matchResultEvent = buildMatchResultEvent(saved, homeTeam, awayTeam, homeScore, awayScore);
        Runnable publish = () -> {
            eventPublisher.publishMatchFinished(matchFinishedEvent);
            if (matchResultEvent != null) {
                eventPublisher.publishMatchResult(matchResultEvent);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() { publish.run(); }
            });
        } else {
            publish.run();
        }
        return saved;
    }

    @Transactional
    public void delete(UUID id) {
        if (!matchRepository.existsById(id)) {
            throw new NotFoundException("Match with id " + id + " not found");
        }

        matchRepository.deleteById(id);
    }

    @Transactional
    public List<Match> scheduleLeague(League league, List<Team> teams, LocalDate startDate) {
        validateScheduleInput(teams);
        List<Match> matches = schedulerService.schedule(league, teams, startDate);
        return matchRepository.saveAll(matches);
    }

    private void validateScheduleInput(List<Team> teams) {
        if (teams.size() < 2) {
            throw new BadRequestException("At least two teams are required");
        }

        if (teams.stream().map(Team::getId).distinct().count() != teams.size()) {
            throw new BadRequestException("Team list must not contain duplicates");
        }
    }

    private void validateMatch(Match match) {
        if (match.getHomeTeam().getId().equals(match.getAwayTeam().getId())) {
            throw new BadRequestException("Teams must be different");
        }

        if (match.getMatchDateTime().isBefore(OffsetDateTime.now(ZoneOffset.UTC))) {
            throw new BadRequestException("Match date cannot be in the past");
        }
    }

    private void validateNotPlayed(Match match) {
        if (isPlayed(match)) {
            throw new BadRequestException("Cannot modify a finished match");
        }
    }

    private boolean isPlayed(Match match) {
        return match.getHomeTeamScore() != null && match.getAwayTeamScore() != null && match.getMatchEndingType() != null;
    }

    private MatchResultEvent buildMatchResultEvent(Match match, Team homeTeam, Team awayTeam, int homeScore, int awayScore) {
        List<UUID> recipientIds = Stream.of(homeTeam.getManagerId(), awayTeam.getManagerId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (recipientIds.isEmpty()) {
            return null;
        }

        return new MatchResultEvent(
                recipientIds,
                match.getId(),
                match.getLeague().getId(),
                homeTeam.getId(),
                awayTeam.getId(),
                homeTeam.getName(),
                awayTeam.getName(),
                homeScore,
                awayScore,
                OffsetDateTime.now(ZoneOffset.UTC)
        );
    }
}
