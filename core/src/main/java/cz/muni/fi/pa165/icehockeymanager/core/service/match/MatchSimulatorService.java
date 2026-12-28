package cz.muni.fi.pa165.icehockeymanager.core.service.match;

import cz.muni.fi.pa165.icehockeymanager.common.event.PlayerStatLine;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.MatchEndingType;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.service.player.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulates ice hockey matches using a Poisson goal model.
 *
 * <p>Each team's expected goals (lambda) are derived from roster ratings scaled against
 * the opponent's defense. Goals are then sampled from a Poisson distribution and
 * attributed to individual players weighted by their shooting accuracy.
 *
 * <p>Ties after regulation are resolved by a single overtime or shootout goal,
 * so every match always produces a winner.
 */
@Component
@RequiredArgsConstructor
public class MatchSimulatorService {

    private static final double BASE_GOALS = 3.0;
    private static final double HOME_ADVANTAGE = 1.1;
    private static final double DEFAULT_RATING = 50.0;

    private final PlayerService playerService;

    public record SimulationResult(int homeScore, int awayScore, MatchEndingType endingType, List<PlayerStatLine> playerStats) {}

    /**
     * Simulates a match between two teams.
     *
     * <p>Expected goals for each team: {@code (offenseRating / opponentDefense) * BASE_GOALS},
     * with a 10 % home advantage applied to the home team.
     * Actual goals are sampled via {@link #samplePoisson}.
     *
     * @return scores, ending type, and per-player goal/assist lines
     */
    public SimulationResult simulate(UUID homeTeamId, UUID awayTeamId) {
        List<Player> homePlayers = playerService.findByTeamId(homeTeamId);
        List<Player> awayPlayers = playerService.findByTeamId(awayTeamId);

        double homeOffense = offenseRating(homePlayers);
        double awayOffense = offenseRating(awayPlayers);
        double homeDefense = defenseRating(homePlayers);
        double awayDefense = defenseRating(awayPlayers);

        double homeExpected = (homeOffense / awayDefense) * BASE_GOALS * HOME_ADVANTAGE;
        double awayExpected = (awayOffense / homeDefense) * BASE_GOALS;

        int homeScore = samplePoisson(homeExpected);
        int awayScore = samplePoisson(awayExpected);

        MatchEndingType ending;
        if (homeScore != awayScore) {
            ending = MatchEndingType.REGULAR;
        } else {
            // Tied after regulation: go to overtime or shootout, one team scores
            ThreadLocalRandom rng = ThreadLocalRandom.current();
            ending = rng.nextBoolean() ? MatchEndingType.OVERTIME : MatchEndingType.SHOOTOUT;
            if (rng.nextBoolean()) homeScore++;
            else awayScore++;
        }

        List<PlayerStatLine> playerStats = new ArrayList<>();
        playerStats.addAll(assignGoals(homePlayers, homeTeamId, homeScore));
        playerStats.addAll(assignGoals(awayPlayers, awayTeamId, awayScore));

        return new SimulationResult(homeScore, awayScore, ending, playerStats);
    }

    /**
     * Distributes {@code goals} among eligible players (non-goalkeepers) weighted by
     * {@code shootingAccuracy}. Each goal also awards an assist to a randomly chosen
     * teammate. Goalkeepers are excluded unless the roster contains no outfield players.
     */
    private List<PlayerStatLine> assignGoals(List<Player> players, UUID teamId, int goals) {
        if (players.isEmpty() || goals == 0) return List.of();

        List<Player> scorers = players.stream()
                .filter(p -> p.getPosition() != Position.GOALKEEPER)
                .toList();
        if (scorers.isEmpty()) scorers = players;

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double totalWeight = scorers.stream().mapToDouble(Player::getShootingAccuracy).sum();
        Map<UUID, int[]> stats = new HashMap<>();

        for (int i = 0; i < goals; i++) {
            Player scorer = weightedPick(scorers, totalWeight, rng);
            stats.computeIfAbsent(scorer.getId(), _ -> new int[2])[0]++;

            if (scorers.size() > 1) {
                List<Player> eligible = scorers.stream()
                        .filter(p -> !p.getId().equals(scorer.getId()))
                        .toList();
                Player assister = eligible.get(rng.nextInt(eligible.size()));
                stats.computeIfAbsent(assister.getId(), _ -> new int[2])[1]++;
            }
        }

        return stats.entrySet().stream()
                .map(e -> new PlayerStatLine(e.getKey(), teamId, e.getValue()[0], e.getValue()[1]))
                .toList();
    }

    /** Picks a player with probability proportional to their {@code shootingAccuracy}. */
    private Player weightedPick(List<Player> players, double totalWeight, ThreadLocalRandom rng) {
        double r = rng.nextDouble() * totalWeight;
        double cumulative = 0;
        for (Player p : players) {
            cumulative += p.getShootingAccuracy();
            if (r <= cumulative) return p;
        }
        return players.getLast();
    }

    /**
     * Offensive strength: average of {@code shootingAccuracy * 0.4 + speed * 0.35 + currentForm * 0.25}.
     * Falls back to {@value DEFAULT_RATING} for an empty roster.
     */
    private double offenseRating(List<Player> players) {
        if (players.isEmpty()) return DEFAULT_RATING;
        return players.stream()
                .mapToDouble(p -> p.getShootingAccuracy() * 0.4 + p.getSpeed() * 0.35 + p.getCurrentForm() * 0.25)
                .average()
                .orElse(DEFAULT_RATING);
    }

    /**
     * Defensive strength: average of {@code defensiveAbility * 0.5 + endurance * 0.3 + currentForm * 0.2}.
     * Falls back to {@value DEFAULT_RATING} for an empty roster.
     */
    private double defenseRating(List<Player> players) {
        if (players.isEmpty()) return DEFAULT_RATING;
        return players.stream()
                .mapToDouble(p -> p.getDefensiveAbility() * 0.5 + p.getEndurance() * 0.3 + p.getCurrentForm() * 0.2)
                .average()
                .orElse(DEFAULT_RATING);
    }

    /**
     * Samples a Poisson-distributed integer using Knuth's algorithm:
     * repeatedly multiply uniform[0,1) samples until their product drops below
     * {@code e^(-lambda)}; the number of iterations minus one is the sample.
     */
    private int samplePoisson(double lambda) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double threshold = Math.exp(-lambda);
        int count = 0;
        double product = 1.0;
        do {
            count++;
            product *= rng.nextDouble();
        } while (product > threshold);
        return count - 1;
    }
}
