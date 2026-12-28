package cz.muni.fi.pa165.icehockeymanager.core.service.match;

import cz.muni.fi.pa165.icehockeymanager.common.event.PlayerStatLine;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.MatchEndingType;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.service.player.PlayerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class MatchSimulatorServiceTest {

    @Mock
    private PlayerService playerService;

    @InjectMocks
    private MatchSimulatorService simulatorService;

    private Player player(int shooting, int speed, int form, int defense, int endurance) {
        return player(UUID.randomUUID(), shooting, speed, form, defense, endurance, Position.FORWARD);
    }

    private Player player(UUID id, int shooting, int speed, int form, int defense, int endurance, Position position) {
        return Player.builder()
                .id(id)
                .name("Player")
                .nationality("CZ")
                .position(position)
                .age(25)
                .shootingAccuracy(shooting)
                .speed(speed)
                .currentForm(form)
                .defensiveAbility(defense)
                .endurance(endurance)
                .build();
    }

    @Test
    void simulate_playerStatsTotalGoalsMatchScores() {
        UUID homeId = UUID.randomUUID();
        UUID awayId = UUID.randomUUID();
        Mockito.when(playerService.findByTeamId(homeId)).thenReturn(List.of(
                player(70, 80, 75, 60, 65),
                player(60, 70, 70, 65, 70)
        ));
        Mockito.when(playerService.findByTeamId(awayId)).thenReturn(List.of(
                player(65, 75, 70, 70, 65),
                player(55, 65, 60, 75, 80)
        ));

        for (int i = 0; i < 50; i++) {
            MatchSimulatorService.SimulationResult result = simulatorService.simulate(homeId, awayId);

            int homeGoals = result.playerStats().stream()
                    .filter(s -> s.teamId().equals(homeId))
                    .mapToInt(PlayerStatLine::goals).sum();
            int awayGoals = result.playerStats().stream()
                    .filter(s -> s.teamId().equals(awayId))
                    .mapToInt(PlayerStatLine::goals).sum();

            assertThat(homeGoals).isEqualTo(result.homeScore());
            assertThat(awayGoals).isEqualTo(result.awayScore());
        }
    }

    @Test
    void simulate_goalkeepersNotScoringWhenNonGkPresent() {
        UUID homeId = UUID.randomUUID();
        UUID awayId = UUID.randomUUID();
        UUID gkId = UUID.randomUUID();
        Mockito.when(playerService.findByTeamId(homeId)).thenReturn(List.of(
                player(gkId, 50, 50, 50, 80, 80, Position.GOALKEEPER),
                player(UUID.randomUUID(), 80, 80, 80, 50, 50, Position.FORWARD),
                player(UUID.randomUUID(), 80, 80, 80, 50, 50, Position.FORWARD)
        ));
        Mockito.when(playerService.findByTeamId(awayId)).thenReturn(List.of(player(50, 50, 50, 50, 50)));

        for (int i = 0; i < 100; i++) {
            MatchSimulatorService.SimulationResult result = simulatorService.simulate(homeId, awayId);
            boolean gkScored = result.playerStats().stream()
                    .anyMatch(s -> s.playerId().equals(gkId) && s.goals() > 0);
            assertThat(gkScored).isFalse();
        }
    }

    @Test
    void simulate_playerStatsEmptyForTeamWithNoPlayers() {
        UUID homeId = UUID.randomUUID();
        UUID awayId = UUID.randomUUID();
        Mockito.when(playerService.findByTeamId(homeId)).thenReturn(List.of());
        Mockito.when(playerService.findByTeamId(awayId)).thenReturn(List.of(player(70, 70, 70, 70, 70)));

        for (int i = 0; i < 20; i++) {
            MatchSimulatorService.SimulationResult result = simulatorService.simulate(homeId, awayId);
            boolean homeHasStats = result.playerStats().stream().anyMatch(s -> s.teamId().equals(homeId));
            assertThat(homeHasStats).isFalse();
        }
    }

    @Test
    void simulate_withPlayers_producesNonNegativeScoresAndNoTie() {
        UUID homeId = UUID.randomUUID();
        UUID awayId = UUID.randomUUID();
        Mockito.when(playerService.findByTeamId(homeId)).thenReturn(List.of(player(70, 80, 75, 60, 65)));
        Mockito.when(playerService.findByTeamId(awayId)).thenReturn(List.of(player(65, 70, 70, 70, 75)));

        MatchSimulatorService.SimulationResult result = simulatorService.simulate(homeId, awayId);

        assertThat(result).isNotNull();
        assertThat(result.homeScore()).isGreaterThanOrEqualTo(0);
        assertThat(result.awayScore()).isGreaterThanOrEqualTo(0);
        assertThat(result.endingType()).isNotNull();
        assertThat(result.homeScore()).isNotEqualTo(result.awayScore());
    }

    @Test
    void simulate_withEmptyRosters_usesDefaultRatingAndProducesValidResult() {
        UUID homeId = UUID.randomUUID();
        UUID awayId = UUID.randomUUID();
        Mockito.when(playerService.findByTeamId(homeId)).thenReturn(List.of());
        Mockito.when(playerService.findByTeamId(awayId)).thenReturn(List.of());

        MatchSimulatorService.SimulationResult result = simulatorService.simulate(homeId, awayId);

        assertThat(result.homeScore()).isGreaterThanOrEqualTo(0);
        assertThat(result.awayScore()).isGreaterThanOrEqualTo(0);
        assertThat(result.homeScore()).isNotEqualTo(result.awayScore());
        assertThat(result.endingType()).isNotNull();
    }

    @Test
    void simulate_resultNeverEndsInTie() {
        UUID homeId = UUID.randomUUID();
        UUID awayId = UUID.randomUUID();
        Mockito.when(playerService.findByTeamId(homeId)).thenReturn(List.of(player(50, 50, 50, 50, 50)));
        Mockito.when(playerService.findByTeamId(awayId)).thenReturn(List.of(player(50, 50, 50, 50, 50)));

        for (int i = 0; i < 50; i++) {
            MatchSimulatorService.SimulationResult result = simulatorService.simulate(homeId, awayId);
            assertThat(result.homeScore()).isNotEqualTo(result.awayScore());
            assertThat(result.endingType()).isIn(
                    MatchEndingType.REGULAR, MatchEndingType.OVERTIME, MatchEndingType.SHOOTOUT
            );
        }
    }

    @Test
    void simulate_overtimeOrShootoutOnlyWhenPoissonTied() {
        UUID homeId = UUID.randomUUID();
        UUID awayId = UUID.randomUUID();
        Mockito.when(playerService.findByTeamId(homeId)).thenReturn(List.of(player(50, 50, 50, 50, 50)));
        Mockito.when(playerService.findByTeamId(awayId)).thenReturn(List.of(player(50, 50, 50, 50, 50)));

        for (int i = 0; i < 50; i++) {
            MatchSimulatorService.SimulationResult result = simulatorService.simulate(homeId, awayId);
            if (result.endingType() == MatchEndingType.OVERTIME
                    || result.endingType() == MatchEndingType.SHOOTOUT) {
                // Tie-break adds exactly 1 goal so the winner's score = loser's score + 1
                int scoreDiff = Math.abs(result.homeScore() - result.awayScore());
                assertThat(scoreDiff).isEqualTo(1);
            }
        }
    }
}
