package cz.muni.fi.pa165.icehockeymanager.core.facade.team;

import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.PlayerDto;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.AddPlayerRequest;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.CreateTeamRequest;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.RemovePlayerRequest;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.TeamDto;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.UpdateTeamRequest;
import cz.muni.fi.pa165.icehockeymanager.core.mappers.player.PlayerMapper;
import cz.muni.fi.pa165.icehockeymanager.core.mappers.team.TeamMapper;
import cz.muni.fi.pa165.icehockeymanager.core.service.team.TeamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamFacadeTest {

    @Mock
    private TeamService teamService;

    @Mock
    private PlayerMapper playerMapper;

    @Mock
    private TeamMapper teamMapper;

    private TeamFacade teamFacade;

    @BeforeEach
    void setUp() {
        teamFacade = new TeamFacade(teamService, playerMapper, teamMapper);
    }

    @Test
    void createTeam_shouldCallServiceAndMapToDto() {
        UUID id = UUID.randomUUID();
        Team team = Team.builder().id(id).name("Boston Bruins").budget(5_000_000L).build();
        TeamDto teamDto = new TeamDto(id, "Boston Bruins", null, null, 5_000_000L);

        when(teamService.createTeam("Boston Bruins", 5_000_000L)).thenReturn(team);
        when(teamMapper.mapToDto(team)).thenReturn(teamDto);

        TeamDto result = teamFacade.createTeam(new CreateTeamRequest("Boston Bruins", 5_000_000L));

        verify(teamService).createTeam("Boston Bruins", 5_000_000L);
        assertThat(result.id()).isEqualTo(id);
        assertThat(result.name()).isEqualTo("Boston Bruins");
        assertThat(result.budget()).isEqualTo(5_000_000L);
    }

    @Test
    void updateTeam_shouldCallServiceAndMapToDto() {
        UUID id = UUID.randomUUID();
        Team team = Team.builder().id(id).name("Updated Bruins").build();
        TeamDto teamDto = new TeamDto(id, "Updated Bruins", null, null, 0L);

        when(teamService.updateTeam(id, "Updated Bruins", null)).thenReturn(team);
        when(teamMapper.mapToDto(team)).thenReturn(teamDto);

        TeamDto result = teamFacade.updateTeam(id, new UpdateTeamRequest("Updated Bruins", null));

        verify(teamService).updateTeam(id, "Updated Bruins", null);
        assertThat(result.id()).isEqualTo(id);
        assertThat(result.name()).isEqualTo("Updated Bruins");
    }

    @Test
    void addPlayer_shouldMapToDto() {
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Team team = Team.builder().id(teamId).name("Boston Bruins").build();
        TeamDto teamDto = new TeamDto(teamId, "Boston Bruins", null, null, 0L);

        when(teamService.addPlayer(teamId, playerId)).thenReturn(team);
        when(teamMapper.mapToDto(team)).thenReturn(teamDto);

        TeamDto result = teamFacade.addPlayer(new AddPlayerRequest(teamId, playerId));

        assertThat(result.id()).isEqualTo(teamId);
    }

    @Test
    void removePlayer_shouldMapToDto() {
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Team team = Team.builder().id(teamId).name("Boston Bruins").build();
        TeamDto teamDto = new TeamDto(teamId, "Boston Bruins", null, null, 0L);

        when(teamService.removePlayer(teamId, playerId)).thenReturn(team);
        when(teamMapper.mapToDto(team)).thenReturn(teamDto);

        TeamDto result = teamFacade.removePlayer(new RemovePlayerRequest(teamId, playerId));

        assertThat(result.id()).isEqualTo(teamId);
    }

    @Test
    void getPlayersByTeam_shouldMapPlayerDtos() {
        UUID teamId = UUID.randomUUID();
        Player player = player(UUID.randomUUID(), "Player A");
        PlayerDto playerDto = playerDto(player.getId(), "Player A");

        when(teamService.getPlayersByTeam(teamId)).thenReturn(List.of(player));
        when(playerMapper.mapToDtoList(List.of(player))).thenReturn(List.of(playerDto));

        List<PlayerDto> result = teamFacade.getPlayersByTeam(teamId);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().name()).isEqualTo("Player A");
    }

    @Test
    void getFreeAgents_shouldMapPlayerDtos() {
        Player player = player(UUID.randomUUID(), "Free Agent");
        PlayerDto playerDto = playerDto(player.getId(), "Free Agent");

        when(teamService.getFreeAgents()).thenReturn(List.of(player));
        when(playerMapper.mapToDtoList(List.of(player))).thenReturn(List.of(playerDto));

        List<PlayerDto> result = teamFacade.getFreeAgents();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().name()).isEqualTo("Free Agent");
    }

    @Test
    void getAllTeams_shouldMapToDtoList() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        Team team1 = Team.builder().id(id1).name("Team A").build();
        Team team2 = Team.builder().id(id2).name("Team B").build();
        TeamDto dto1 = new TeamDto(id1, "Team A", null, null, 0L);
        TeamDto dto2 = new TeamDto(id2, "Team B", null, null, 0L);

        when(teamService.getAllTeams()).thenReturn(List.of(team1, team2));
        when(teamMapper.mapToDtoList(List.of(team1, team2))).thenReturn(List.of(dto1, dto2));

        List<TeamDto> result = teamFacade.getAllTeams();

        verify(teamService).getAllTeams();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).name()).isEqualTo("Team A");
        assertThat(result.get(1).name()).isEqualTo("Team B");
    }

    @Test
    void assignManager_shouldCallServiceAndMapToDto() {
        UUID teamId = UUID.randomUUID();
        UUID managerId = UUID.randomUUID();
        Team team = Team.builder().id(teamId).name("Boston Bruins").managerId(managerId).build();
        TeamDto teamDto = new TeamDto(teamId, "Boston Bruins", managerId, null, 0L);

        when(teamService.assignManager(teamId, managerId)).thenReturn(team);
        when(teamMapper.mapToDto(team)).thenReturn(teamDto);

        TeamDto result = teamFacade.assignManager(teamId, managerId);

        verify(teamService).assignManager(teamId, managerId);
        assertThat(result.managerId()).isEqualTo(managerId);
    }

    private Player player(UUID id, String name) {
        return Player.builder()
                .id(id)
                .name(name)
                .nationality("Czech")
                .position(Position.FORWARD)
                .age(25)
                .shootingAccuracy(80)
                .speed(80)
                .endurance(80)
                .defensiveAbility(80)
                .currentForm(80)
                .build();
    }

    private PlayerDto playerDto(UUID id, String name) {
        return new PlayerDto(
                id,
                name,
                "Czech",
                Position.FORWARD,
                25,
                80,
                80,
                80,
                80,
                80,
                0,
                80.0
        );
    }
}
