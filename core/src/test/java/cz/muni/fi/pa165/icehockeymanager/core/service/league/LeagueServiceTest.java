package cz.muni.fi.pa165.icehockeymanager.core.service.league;

import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.*;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.Match;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.messaging.CoreEventPublisher;
import cz.muni.fi.pa165.icehockeymanager.core.repository.league.LeagueRepository;
import cz.muni.fi.pa165.icehockeymanager.core.service.match.MatchService;
import cz.muni.fi.pa165.icehockeymanager.core.service.team.TeamService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class LeagueServiceTest {

    @Mock
    private LeagueRepository leagueRepository;

    @Mock
    private MatchService matchService;

    @Mock
    private TeamService teamService;

    @Mock
    private CoreEventPublisher eventPublisher;

    @InjectMocks
    private LeagueService leagueService;

    private LeagueSettings createSettings() {
        return new LeagueSettings(
                50_000_000,
                20,
                30,
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1)
        );
    }

    private League createLeague(Long id) {
        return League.builder()
                .id(id)
                .name("Test League")
                .settings(new LeagueSettings(
                        50_000_000,
                        20,
                        30,
                        LocalDate.now().minusDays(1),
                        LocalDate.now().plusDays(1)
                ))
                .leagueState(LeagueState.PENDING)
                .build();
    }

    private Team team(UUID id) {
        return Team.builder().id(id).name("Team " + id).build();
    }


    @Test
    void createLeague_shouldSaveLeague() {
        when(leagueRepository.existsByLeagueStateIn(any())).thenReturn(false);
        when(leagueRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        League result = leagueService.createLeague("NHL", createSettings());

        assertThat(result.getName()).isEqualTo("NHL");
        assertThat(result.getLeagueState()).isEqualTo(LeagueState.PENDING);
        verify(leagueRepository).save(any());
    }

    @Test
    void createLeague_shouldFail_whenActiveLeagueExists() {
        when(leagueRepository.existsByLeagueStateIn(any())).thenReturn(true);

        assertThrows(BadRequestException.class,
                () -> leagueService.createLeague("Test", createSettings()));
    }



    @Test
    void updateLeague_shouldUpdateFields() {
        Long id = 1L;
        League league = createLeague(1L);

        when(leagueRepository.findById(id)).thenReturn(Optional.of(league));
        when(leagueRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        LeagueSettings patch = new LeagueSettings(60_000_000, 22, 32, LocalDate.now(), LocalDate.now().plusDays(10));

        League result = leagueService.updateLeague(id, "Updated", patch);

        assertThat(result.getName()).isEqualTo("Updated");
        assertThat(result.getSettings().getSalaryCap()).isEqualTo(60_000_000);
    }

    @Test
    void updateLeague_shouldFail_whenNotFound() {
        when(leagueRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> leagueService.updateLeague(1L, null, emptyPatch()));
    }

    @Test
    void updateLeague_shouldFail_whenNotPending() {
        League league = createLeague(1L);
        league.setLeagueState(LeagueState.ACTIVE);

        when(leagueRepository.findById(anyLong())).thenReturn(Optional.of(league));

        assertThrows(BadRequestException.class,
                () -> leagueService.updateLeague(1L, null, emptyPatch()));
    }


    @Test
    void getLeagueById_shouldReturnLeague() {
        League league = createLeague(1L);

        when(leagueRepository.findById(1L)).thenReturn(Optional.of(league));

        League result = leagueService.getLeagueById(1L);

        assertThat(result).isEqualTo(league);
    }

    @Test
    void getLeagueById_shouldFail_whenNotFound() {
        when(leagueRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> leagueService.getLeagueById(1L));
    }

    @Test
    void getLatestLeague_shouldReturnActiveLeagueWhenPresent() {
        League activeLeague = createLeague(2L);
        activeLeague.setLeagueState(LeagueState.ACTIVE);

        when(leagueRepository.findOneByLeagueState(LeagueState.ACTIVE))
                .thenReturn(Optional.of(activeLeague));

        League result = leagueService.getLatestLeague();

        assertThat(result).isEqualTo(activeLeague);
        verify(leagueRepository, never()).findFirstByOrderByIdDesc();
    }

    @Test
    void getLatestLeague_shouldReturnHighestIdLeagueWhenNoActiveLeagueExists() {
        League latestLeague = createLeague(3L);
        latestLeague.setLeagueState(LeagueState.FINISHED);

        when(leagueRepository.findOneByLeagueState(LeagueState.ACTIVE))
                .thenReturn(Optional.empty());
        when(leagueRepository.findFirstByOrderByIdDesc())
                .thenReturn(Optional.of(latestLeague));

        League result = leagueService.getLatestLeague();

        assertThat(result).isEqualTo(latestLeague);
    }

    @Test
    void getLatestLeague_shouldFail_whenNoLeagueExists() {
        when(leagueRepository.findOneByLeagueState(LeagueState.ACTIVE))
                .thenReturn(Optional.empty());
        when(leagueRepository.findFirstByOrderByIdDesc())
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> leagueService.getLatestLeague());
    }


    @Test
    void getStandings_shouldCalculateStats() {
        UUID teamA = UUID.randomUUID();
        UUID teamB = UUID.randomUUID();

        League league = createLeague(1L);

        Match match = new Match();
        match.setHomeTeam(Team.builder().id(teamA).build());
        match.setAwayTeam(Team.builder().id(teamB).build());
        match.setHomeTeamScore(3);
        match.setAwayTeamScore(1);

        when(leagueRepository.findById(1L)).thenReturn(Optional.of(league));
        when(teamService.getTeamsByLeague(1L)).thenReturn(List.of(team(teamA), team(teamB)));
        when(matchService.findAllByLeague(any())).thenReturn(List.of(match));

        var standings = leagueService.getStandings(1L);

        assertThat(standings).isNotEmpty();

        var teamAStanding = standings.stream()
                .filter(s -> s.teamId().equals(teamA))
                .findFirst()
                .orElseThrow();

        assertThat(teamAStanding.wins()).isEqualTo(1);
    }


    @Test
    void startLeague_shouldActivateLeague() {
        League league = createLeague(1L);

        when(leagueRepository.findOneByLeagueState(LeagueState.PENDING))
                .thenReturn(Optional.of(league));
        when(teamService.getTeamsByLeague(league.getId()))
                .thenReturn(List.of(team(UUID.randomUUID()), team(UUID.randomUUID())));
        when(teamService.getPlayersByTeam(any(UUID.class)))
                .thenReturn(Collections.nCopies(20, mock(Player.class)));
        when(leagueRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        League result = leagueService.startLeague();

        assertThat(result.getLeagueState()).isEqualTo(LeagueState.ACTIVE);
    }

    @Test
    void startLeague_shouldFail_whenTeamBelowMinRoster() {
        League league = createLeague(1L);
        Team underStaffed = team(UUID.randomUUID());

        when(leagueRepository.findOneByLeagueState(LeagueState.PENDING))
                .thenReturn(Optional.of(league));
        when(teamService.getTeamsByLeague(league.getId()))
                .thenReturn(List.of(underStaffed, team(UUID.randomUUID())));
        when(teamService.getPlayersByTeam(underStaffed.getId()))
                .thenReturn(Collections.nCopies(5, mock(Player.class)));

        assertThrows(BadRequestException.class, () -> leagueService.startLeague());
    }

    @Test
    void startLeague_shouldFail_whenTeamAboveMaxRoster() {
        League league = createLeague(1L);
        Team overStaffed = team(UUID.randomUUID());

        when(leagueRepository.findOneByLeagueState(LeagueState.PENDING))
                .thenReturn(Optional.of(league));
        when(teamService.getTeamsByLeague(league.getId()))
                .thenReturn(List.of(overStaffed, team(UUID.randomUUID())));
        when(teamService.getPlayersByTeam(overStaffed.getId()))
                .thenReturn(Collections.nCopies(35, mock(Player.class)));

        assertThrows(BadRequestException.class, () -> leagueService.startLeague());
    }

    @Test
    void startLeague_shouldFail_whenNoPendingLeague() {
        when(leagueRepository.findOneByLeagueState(LeagueState.PENDING))
                .thenReturn(Optional.empty());

        assertThrows(BadRequestException.class,
                () -> leagueService.startLeague());
    }

    @Test
    void startLeague_shouldFail_whenInvalidSettings() {
        League league = createLeague(1L);
        league.setSettings(null);

        when(leagueRepository.findOneByLeagueState(LeagueState.PENDING))
                .thenReturn(Optional.of(league));
        when(teamService.getTeamsByLeague(league.getId()))
                .thenReturn(List.of(team(UUID.randomUUID()), team(UUID.randomUUID())));

        assertThrows(BadRequestException.class,
                () -> leagueService.startLeague());
    }

    @Test
    void startLeague_shouldFail_whenNotEnoughTeams() {
        League league = createLeague(1L);

        when(leagueRepository.findOneByLeagueState(LeagueState.PENDING))
                .thenReturn(Optional.of(league));
        when(teamService.getTeamsByLeague(league.getId()))
                .thenReturn(List.of(team(UUID.randomUUID())));

        assertThrows(BadRequestException.class,
                () -> leagueService.startLeague());
    }

    @Test
    void finishLeague_shouldFinishLeagueAndUnenrollTeams() {
        League league = createLeague(1L);
        league.setLeagueState(LeagueState.ACTIVE);
        UUID teamId = UUID.randomUUID();

        when(leagueRepository.findOneByLeagueState(LeagueState.ACTIVE))
                .thenReturn(Optional.of(league));
        when(teamService.getTeamsByLeague(league.getId()))
                .thenReturn(List.of(team(teamId)));
        when(leagueRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        League result = leagueService.finishLeague();

        assertThat(result.getLeagueState()).isEqualTo(LeagueState.FINISHED);
        verify(teamService).unenrollAllFromLeague(league.getId());
        verify(eventPublisher).publishLeagueFinished(any());
    }

    @Test
    void finishLeague_shouldFail_whenNoActiveLeague() {
        when(leagueRepository.findOneByLeagueState(LeagueState.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(BadRequestException.class, () -> leagueService.finishLeague());
    }

    @Test
    void enrollTeam_shouldFail_whenTeamAlreadyInLeague() {
        League league = createLeague(1L);
        Team enrolledTeam = Team.builder().id(UUID.randomUUID()).name("Team").league(League.builder().id(99L).build()).build();

        when(leagueRepository.findById(1L)).thenReturn(Optional.of(league));
        when(teamService.getTeamById(enrolledTeam.getId())).thenReturn(enrolledTeam);

        assertThrows(BadRequestException.class,
                () -> leagueService.enrollTeam(1L, enrolledTeam.getId()));
    }

    private LeagueSettings emptyPatch() {
        return new LeagueSettings(null, null, null, null, null);
    }
}
