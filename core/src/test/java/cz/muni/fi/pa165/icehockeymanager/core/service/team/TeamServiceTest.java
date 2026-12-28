package cz.muni.fi.pa165.icehockeymanager.core.service.team;

import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.repository.team.TeamRepository;
import cz.muni.fi.pa165.icehockeymanager.core.service.player.PlayerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private PlayerService playerService;

    private TeamService teamService;

    @BeforeEach
    void setUp() {
        teamService = new TeamService(teamRepository, playerService);
    }

    @Test
    void createTeam_shouldBuildAndSaveTeam() {
        Team savedTeam = Team.builder().id(UUID.randomUUID()).name("Brno Kometa").budget(3_000_000L).build();

        when(teamRepository.save(any(Team.class))).thenReturn(savedTeam);

        Team result = teamService.createTeam("Brno Kometa", 3_000_000L);

        ArgumentCaptor<Team> captor = ArgumentCaptor.forClass(Team.class);
        verify(teamRepository).save(captor.capture());

        Team toSave = captor.getValue();
        assertThat(toSave.getId()).isNull();
        assertThat(toSave.getName()).isEqualTo("Brno Kometa");
        assertThat(toSave.getBudget()).isEqualTo(3_000_000L);
        assertThat(result).isSameAs(savedTeam);
    }

    @Test
    void getPlayersByTeam_shouldReturnPlayers() {
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Team team = Team.builder().id(teamId).name("Team").build();
        Player player = player(playerId, "Player A");

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));
        when(playerService.findByTeamId(teamId)).thenReturn(List.of(player));

        List<Player> result = teamService.getPlayersByTeam(teamId);

        assertThat(result).containsExactly(player);
    }

    @Test
    void getFreeAgents_shouldReturnOnlyFreeAgents() {
        Player freeAgent = player(UUID.randomUUID(), "Free Agent");

        when(playerService.findFreeAgents()).thenReturn(List.of(freeAgent));

        List<Player> result = teamService.getFreeAgents();

        assertThat(result).containsExactly(freeAgent);
    }

    @Test
    void updateTeam_shouldUpdateFieldsAndSaveTeam() {
        UUID teamId = UUID.randomUUID();
        Team existingTeam = Team.builder().id(teamId).name("Old Team").build();
        Team savedTeam = Team.builder().id(teamId).name("Updated Team").build();

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(existingTeam));
        when(teamRepository.save(any(Team.class))).thenReturn(savedTeam);

        Team result = teamService.updateTeam(teamId, "Updated Team", null);

        assertThat(result).isSameAs(savedTeam);
    }

    @Test
    void updateTeam_shouldThrowException_whenTeamNotFound() {
        UUID teamId = UUID.randomUUID();

        when(teamRepository.findById(teamId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> teamService.updateTeam(teamId, "Updated Team", null))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Team not found");

        verify(teamRepository, never()).save(any());
    }

    @Test
    void addPlayer_shouldAssignPlayerToTeam() {
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Team team = Team.builder().id(teamId).name("Team").build();
        Player freeAgent = player(playerId, "Player A");

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));
        when(playerService.getPlayerById(playerId)).thenReturn(freeAgent);

        teamService.addPlayer(teamId, playerId);

        verify(playerService).assignToTeam(playerId, team);
    }

    @Test
    void addPlayer_shouldThrow_whenPlayerAlreadyAssignedToAnotherTeam() {
        UUID teamId = UUID.randomUUID();
        UUID otherTeamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Team team = Team.builder().id(teamId).name("Team A").build();
        Player assignedPlayer = player(playerId, "Player A");
        assignedPlayer.setTeam(Team.builder().id(otherTeamId).build());

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));
        when(playerService.getPlayerById(playerId)).thenReturn(assignedPlayer);

        assertThatThrownBy(() -> teamService.addPlayer(teamId, playerId))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Player already assigned to another team");
    }

    @Test
    void removePlayer_shouldReleasePlayerFromTeam() {
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Team team = Team.builder().id(teamId).name("Team A").build();
        Player playerInTeam = player(playerId, "Player");
        playerInTeam.setTeam(Team.builder().id(teamId).build());

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));
        when(playerService.getPlayerById(playerId)).thenReturn(playerInTeam);

        teamService.removePlayer(teamId, playerId);

        verify(playerService).releaseFromTeam(playerId);
    }

    @Test
    void removePlayer_shouldThrow_whenPlayerIsNotInTeam() {
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Team team = Team.builder().id(teamId).name("Team A").build();
        Player playerNotInTeam = player(playerId, "Player");

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));
        when(playerService.getPlayerById(playerId)).thenReturn(playerNotInTeam);

        assertThatThrownBy(() -> teamService.removePlayer(teamId, playerId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Player is not in the team");
    }

    @Test
    void assignManager_shouldAssign_whenTeamHasNoManager() {
        UUID teamId = UUID.randomUUID();
        UUID managerId = UUID.randomUUID();
        Team team = Team.builder().id(teamId).name("Team A").build();

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));
        when(teamRepository.findByManagerId(managerId)).thenReturn(Optional.empty());
        when(teamRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Team result = teamService.assignManager(teamId, managerId);

        assertThat(result.getManagerId()).isEqualTo(managerId);
    }

    @Test
    void assignManager_shouldThrow_whenTeamAlreadyHasManager() {
        UUID teamId = UUID.randomUUID();
        UUID existingManager = UUID.randomUUID();
        Team team = Team.builder().id(teamId).name("Team A").managerId(existingManager).build();

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));

        assertThatThrownBy(() -> teamService.assignManager(teamId, UUID.randomUUID()))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Team already has a manager");
    }

    @Test
    void assignManager_shouldThrow_whenManagerAlreadyManagesATeam() {
        UUID teamId = UUID.randomUUID();
        UUID managerId = UUID.randomUUID();
        Team team = Team.builder().id(teamId).name("Team A").build();
        Team alreadyManagedTeam = Team.builder().id(UUID.randomUUID()).managerId(managerId).build();

        when(teamRepository.findById(teamId)).thenReturn(Optional.of(team));
        when(teamRepository.findByManagerId(managerId)).thenReturn(Optional.of(alreadyManagedTeam));

        assertThatThrownBy(() -> teamService.assignManager(teamId, managerId))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("You are already managing a team");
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
}
