package cz.muni.fi.pa165.icehockeymanager.core.service.player;

import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.repository.player.PlayerRepository;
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
class PlayerServiceTest {

    @Mock
    private PlayerRepository playerRepository;

    private PlayerService playerService;

    private Player forward;
    private Player goalkeeper;
    private Player defender;

    @BeforeEach
    void setUp() {
        playerService = new PlayerService(playerRepository);

        forward = player(UUID.randomUUID(), "Jaromir Jagr", Position.FORWARD, 90, 85, 80, 60, 88);
        goalkeeper = player(UUID.randomUUID(), "Dominik Hasek", Position.GOALKEEPER, 40, 70, 85, 95, 80);
        defender = player(UUID.randomUUID(), "Zdeno Chara", Position.DEFENDER, 65, 75, 90, 88, 70);
    }

    @Test
    void createPlayer_shouldBuildAndSavePlayer() {
        Player savedPlayer = player(UUID.randomUUID(), "New Player", Position.DEFENDER, 70, 75, 80, 85, 72);

        when(playerRepository.save(any(Player.class))).thenReturn(savedPlayer);

        Player result = playerService.createPlayer(
                "New Player", "Slovak", Position.DEFENDER, 22,
                70, 75, 80, 85, 72, 400_000
        );

        ArgumentCaptor<Player> captor = ArgumentCaptor.forClass(Player.class);
        verify(playerRepository).save(captor.capture());

        Player toSave = captor.getValue();
        assertThat(toSave.getId()).isNull();
        assertThat(toSave.getName()).isEqualTo("New Player");
        assertThat(toSave.getPosition()).isEqualTo(Position.DEFENDER);
        assertThat(toSave.getSalary()).isEqualTo(400_000);
        assertThat(result).isSameAs(savedPlayer);
    }

    @Test
    void updatePlayerAttributes_shouldUpdateFieldsAndSave() {
        UUID playerId = forward.getId();

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(forward));
        when(playerRepository.save(any(Player.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Player result = playerService.updatePlayerAttributes(playerId, 95, null, null, null, null, 600_000);

        ArgumentCaptor<Player> captor = ArgumentCaptor.forClass(Player.class);
        verify(playerRepository).save(captor.capture());

        Player updated = captor.getValue();
        assertThat(updated.getShootingAccuracy()).isEqualTo(95);
        assertThat(updated.getSpeed()).isEqualTo(85);
        assertThat(updated.getSalary()).isEqualTo(600_000);
        assertThat(result).isSameAs(updated);
    }

    @Test
    void updatePlayerAttributes_shouldThrowException_whenPlayerNotFound() {
        UUID playerId = UUID.randomUUID();

        when(playerRepository.findById(playerId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> playerService.updatePlayerAttributes(playerId, 95, null, null, null, null, null))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Player not found");

        verify(playerRepository, never()).save(any());
    }

    @Test
    void deletePlayer_shouldDeleteExistingPlayer() {
        UUID playerId = forward.getId();

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(forward));

        playerService.deletePlayer(playerId);

        verify(playerRepository).deleteById(playerId);
    }

    @Test
    void getPlayerById_shouldReturnPlayer() {
        when(playerRepository.findById(forward.getId())).thenReturn(Optional.of(forward));

        Player result = playerService.getPlayerById(forward.getId());

        assertThat(result).isEqualTo(forward);
    }

    @Test
    void getAllPlayers_shouldReturnAllPlayers() {
        when(playerRepository.findAll()).thenReturn(List.of(forward, goalkeeper));

        List<Player> result = playerService.getAllPlayers();

        assertThat(result).containsExactly(forward, goalkeeper);
        verify(playerRepository).findAll();
    }

    @Test
    void findByTeamId_shouldReturnTeamPlayers() {
        UUID teamId = UUID.randomUUID();
        when(playerRepository.findByTeam_Id(teamId)).thenReturn(List.of(forward, defender));

        List<Player> result = playerService.findByTeamId(teamId);

        assertThat(result).containsExactly(forward, defender);
        verify(playerRepository).findByTeam_Id(teamId);
    }

    @Test
    void findFreeAgents_shouldReturnPlayersWithNoTeam() {
        when(playerRepository.findByTeamIsNull()).thenReturn(List.of(goalkeeper));

        List<Player> result = playerService.findFreeAgents();

        assertThat(result).containsExactly(goalkeeper);
        verify(playerRepository).findByTeamIsNull();
    }

    @Test
    void countByTeamId_shouldReturnCount() {
        UUID teamId = UUID.randomUUID();
        when(playerRepository.countByTeam_Id(teamId)).thenReturn(5);

        assertThat(playerService.countByTeamId(teamId)).isEqualTo(5);
        verify(playerRepository).countByTeam_Id(teamId);
    }

    @Test
    void assignToTeam_shouldSetTeamIdAndSave() {
        UUID teamId = UUID.randomUUID();
        Team team = Team.builder().id(teamId).build();
        when(playerRepository.findById(forward.getId())).thenReturn(Optional.of(forward));
        when(playerRepository.save(forward)).thenReturn(forward);

        playerService.assignToTeam(forward.getId(), team);

        assertThat(forward.getTeam()).isEqualTo(team);
        assertThat(forward.getTeam().getId()).isEqualTo(teamId);
        verify(playerRepository).save(forward);
    }

    @Test
    void releaseFromTeam_shouldClearTeamIdAndSave() {
        forward.setTeam(Team.builder().id(UUID.randomUUID()).build());
        when(playerRepository.findById(forward.getId())).thenReturn(Optional.of(forward));
        when(playerRepository.save(forward)).thenReturn(forward);

        playerService.releaseFromTeam(forward.getId());

        assertThat(forward.getTeam()).isNull();
        verify(playerRepository).save(forward);
    }

    @Test
    void calculateOverallRating_forward_usesCorrectWeights() {
        when(playerRepository.findById(forward.getId())).thenReturn(Optional.of(forward));

        double expected = 90 * 0.35 + 85 * 0.25 + 80 * 0.20 + 88 * 0.10 + 60 * 0.10;

        assertThat(playerService.calculateOverallRating(forward.getId())).isEqualTo(expected);
    }

    @Test
    void calculateOverallRating_goalkeeper_usesCorrectWeights() {
        when(playerRepository.findById(goalkeeper.getId())).thenReturn(Optional.of(goalkeeper));

        double expected = 95 * 0.35 + 85 * 0.25 + 70 * 0.20 + 80 * 0.10 + 40 * 0.10;

        assertThat(playerService.calculateOverallRating(goalkeeper.getId())).isEqualTo(expected);
    }

    @Test
    void calculateOverallRating_defender_usesCorrectWeights() {
        when(playerRepository.findById(defender.getId())).thenReturn(Optional.of(defender));

        double expected = 88 * 0.35 + 75 * 0.20 + 90 * 0.20 + 65 * 0.15 + 70 * 0.10;

        assertThat(playerService.calculateOverallRating(defender.getId())).isEqualTo(expected);
    }

    @Test
    void getTopPlayersByPosition_withPosition_filtersAndSortsByRating() {
        Player weakForward = player(UUID.randomUUID(), "Weak Forward", Position.FORWARD, 50, 50, 50, 50, 50);

        when(playerRepository.findByPosition(Position.FORWARD))
                .thenReturn(List.of(weakForward, forward));

        List<Player> top = playerService.getTopPlayersByPosition(Position.FORWARD, 1);

        assertThat(top).hasSize(1);
        assertThat(top.getFirst().getName()).isEqualTo("Jaromir Jagr");
    }

    @Test
    void getTopPlayersByPosition_noPosition_ranksAcrossAll() {
        when(playerRepository.findAll()).thenReturn(List.of(forward, goalkeeper, defender));

        List<Player> top = playerService.getTopPlayersByPosition(null, 2);

        assertThat(top).hasSize(2);
    }

    private Player player(
            UUID id,
            String name,
            Position position,
            int shootingAccuracy,
            int speed,
            int endurance,
            int defensiveAbility,
            int currentForm
    ) {
        return Player.builder()
                .id(id)
                .name(name)
                .nationality("Czech")
                .position(position)
                .age(25)
                .shootingAccuracy(shootingAccuracy)
                .speed(speed)
                .endurance(endurance)
                .defensiveAbility(defensiveAbility)
                .currentForm(currentForm)
                .build();
    }
}
