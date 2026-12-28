package cz.muni.fi.pa165.icehockeymanager.core.facade.league;

import cz.muni.fi.pa165.icehockeymanager.core.domain.league.LeagueSettings;
import cz.muni.fi.pa165.icehockeymanager.core.dto.league.*;
import cz.muni.fi.pa165.icehockeymanager.core.facade.league.LeagueFacade;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.TeamDto;
import cz.muni.fi.pa165.icehockeymanager.core.mappers.league.LeagueMapper;
import cz.muni.fi.pa165.icehockeymanager.core.mappers.team.TeamMapper;
import cz.muni.fi.pa165.icehockeymanager.core.service.league.LeagueService;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeagueFacadeTest {

    @Mock
    private LeagueService leagueService;

    @Mock
    private LeagueMapper leagueMapper;

    @Mock
    private TeamMapper teamMapper;

    private LeagueFacade leagueFacade;

    @BeforeEach
    void setUp() {
        leagueFacade = new LeagueFacade(leagueService, leagueMapper, teamMapper);
    }

    @Test
    void createLeague_shouldCallServiceAndMapToDto() {
        LeagueSettingsDto settingsDto = new LeagueSettingsDto(
                100, 20, 30,
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1)
        );
        LeagueSettings expectedSettings = new LeagueSettings(
                100, 20, 30,
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1)
        );
        CreateLeagueRequest request = new CreateLeagueRequest("NHL", settingsDto);
        League league = mock(League.class);
        LeagueDetailResponse response = response(1L);

        when(leagueService.createLeague("NHL", expectedSettings)).thenReturn(league);
        when(leagueMapper.mapToDto(league)).thenReturn(response);

        LeagueDetailResponse result = leagueFacade.createLeague(request);

        verify(leagueService).createLeague("NHL", expectedSettings);
        verify(leagueMapper).mapToDto(league);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void getLeagueById_shouldCallServiceAndMapToDto() {
        Long leagueId = 1L;
        League league = mock(League.class);
        LeagueDetailResponse response = response(leagueId);

        when(leagueService.getLeagueById(leagueId)).thenReturn(league);
        when(leagueMapper.mapToDto(league)).thenReturn(response);

        LeagueDetailResponse result = leagueFacade.getLeagueById(leagueId);

        verify(leagueService).getLeagueById(leagueId);
        verify(leagueMapper).mapToDto(league);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void getLatestLeague_shouldCallServiceAndMapToDto() {
        League league = mock(League.class);
        LeagueDetailResponse response = response(2L, "ACTIVE");

        when(leagueService.getLatestLeague()).thenReturn(league);
        when(leagueMapper.mapToDto(league)).thenReturn(response);

        LeagueDetailResponse result = leagueFacade.getLatestLeague();

        verify(leagueService).getLatestLeague();
        verify(leagueMapper).mapToDto(league);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void getStandings_shouldCallServiceAndReturnResult() {
        Long leagueId = 1L;

        List<LeagueStandingDto> standings = List.of(
                new LeagueStandingDto(UUID.randomUUID(), "Team A", 1, 10, 5, 20, 30, 18),
                new LeagueStandingDto(UUID.randomUUID(), "Team B", 2, 8, 7, 16, 25, 22)
        );

        when(leagueService.getStandings(leagueId)).thenReturn(standings);

        List<LeagueStandingDto> result = leagueFacade.getStandings(leagueId);

        verify(leagueService).getStandings(leagueId);
        assertThat(result).containsExactlyElementsOf(standings);
    }

    @Test
    void startLeague_shouldCallServiceAndMapToDto() {
        League league = mock(League.class);
        LeagueDetailResponse response = response(1L);

        when(leagueService.startLeague()).thenReturn(league);
        when(leagueMapper.mapToDto(league)).thenReturn(response);

        LeagueDetailResponse result = leagueFacade.startLeague();

        verify(leagueService).startLeague();
        verify(leagueMapper).mapToDto(league);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void updateLeague_shouldCallServiceAndMapToDto() {
        Long leagueId = 1L;
        UpdateLeagueRequest request = new UpdateLeagueRequest(
                "Updated", 120, 22, 32,
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1)
        );
        LeagueSettings expectedPatch = new LeagueSettings(
                120, 22, 32,
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1)
        );

        League league = mock(League.class);
        LeagueDetailResponse response = response(leagueId);

        when(leagueService.updateLeague(leagueId, "Updated", expectedPatch)).thenReturn(league);
        when(leagueMapper.mapToDto(league)).thenReturn(response);

        LeagueDetailResponse result = leagueFacade.updateLeague(leagueId, request);

        verify(leagueService).updateLeague(leagueId, "Updated", expectedPatch);
        verify(leagueMapper).mapToDto(league);

        assertThat(result).isEqualTo(response);
    }

    @Test
    void enrollTeam_shouldCallServiceAndMapToDto() {
        Long leagueId = 1L;
        UUID teamId = UUID.randomUUID();
        Team team = mock(Team.class);
        TeamDto teamDto = new TeamDto(teamId, "Team A", UUID.randomUUID(), leagueId, 0L);

        when(leagueService.enrollTeam(leagueId, teamId)).thenReturn(team);
        when(teamMapper.mapToDto(team)).thenReturn(teamDto);

        TeamDto result = leagueFacade.enrollTeam(leagueId, teamId);

        verify(leagueService).enrollTeam(leagueId, teamId);
        verify(teamMapper).mapToDto(team);
        assertThat(result).isEqualTo(teamDto);
    }

    @Test
    void finishLeague_shouldCallServiceAndMapToDto() {
        League league = mock(League.class);
        LeagueDetailResponse response = response(1L, "FINISHED");

        when(leagueService.finishLeague()).thenReturn(league);
        when(leagueMapper.mapToDto(league)).thenReturn(response);

        LeagueDetailResponse result = leagueFacade.finishLeague();

        verify(leagueService).finishLeague();
        verify(leagueMapper).mapToDto(league);
        assertThat(result).isEqualTo(response);
    }

    private LeagueDetailResponse response(Long id, String state) {
        return new LeagueDetailResponse(
                id,
                "League",
                100,
                20,
                30,
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1),
                state
        );
    }

    private LeagueDetailResponse response(Long id) {
        return response(id, "PENDING");
    }
}
