package cz.muni.fi.pa165.icehockeymanager.history.repository;

import cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult;
import cz.muni.fi.pa165.icehockeymanager.history.domain.TeamMatchRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class TeamMatchHistoryRepositoryTest {

    @Autowired
    private TeamMatchHistoryRepository repository;

    @Test
    void findByTeamId_returnsOnlyThatTeamsRecords() {
        UUID teamA = UUID.randomUUID();
        UUID teamB = UUID.randomUUID();

        save(teamA, UUID.randomUUID(), MatchResult.WIN, 2, 0, OffsetDateTime.now().minusDays(1));
        save(teamB, UUID.randomUUID(), MatchResult.LOSS, 0, 1, OffsetDateTime.now().minusDays(1));

        List<TeamMatchRecord> result = repository.findByTeamIdOrderByPlayedAtDesc(teamA);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTeamId()).isEqualTo(teamA);
    }

    @Test
    void findByTeamId_returnsSortedNewestFirst() {
        UUID teamId = UUID.randomUUID();
        UUID opponentId = UUID.randomUUID();
        OffsetDateTime older = OffsetDateTime.now().minusDays(5);
        OffsetDateTime newer = OffsetDateTime.now().minusDays(1);

        save(teamId, opponentId, MatchResult.LOSS, 0, 2, older);
        save(teamId, opponentId, MatchResult.WIN,  3, 1, newer);

        List<TeamMatchRecord> result = repository.findByTeamIdOrderByPlayedAtDesc(teamId);

        assertThat(result).extracting(TeamMatchRecord::getResult)
                .containsExactly(MatchResult.WIN, MatchResult.LOSS);
    }

    @Test
    void findByTeamId_whenNoRecords_returnsEmptyList() {
        assertThat(repository.findByTeamIdOrderByPlayedAtDesc(UUID.randomUUID())).isEmpty();
    }

    @Test
    void findByTeamIdAndLeagueId_filtersOtherLeagues() {
        UUID teamId = UUID.randomUUID();
        Long leagueA = 10L;
        Long leagueB = 20L;

        saveInLeague(teamId, leagueA, MatchResult.WIN,  2, 0);
        saveInLeague(teamId, leagueB, MatchResult.LOSS, 0, 1);

        List<TeamMatchRecord> result = repository.findByTeamIdAndLeagueIdOrderByPlayedAtDesc(teamId, leagueA);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLeagueId()).isEqualTo(leagueA);
    }

    @Test
    void findByTeamIdAndOpponentId_filtersOtherOpponents() {
        UUID teamId = UUID.randomUUID();
        UUID opponentA = UUID.randomUUID();
        UUID opponentB = UUID.randomUUID();

        save(teamId, opponentA, MatchResult.WIN,  3, 0, OffsetDateTime.now().minusDays(2));
        save(teamId, opponentB, MatchResult.DRAW, 1, 1, OffsetDateTime.now().minusDays(1));

        List<TeamMatchRecord> result = repository.findByTeamIdAndOpponentIdOrderByPlayedAtDesc(teamId, opponentA);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOpponentId()).isEqualTo(opponentA);
    }

    @Test
    void findFirstByTeamId_returnsNewestRecord() {
        UUID teamId = UUID.randomUUID();
        UUID opponentId = UUID.randomUUID();

        save(teamId, opponentId, MatchResult.LOSS, 0, 2, OffsetDateTime.now().minusDays(10));
        save(teamId, opponentId, MatchResult.WIN,  2, 0, OffsetDateTime.now().minusDays(1));

        Optional<TeamMatchRecord> result = repository.findFirstByTeamIdOrderByPlayedAtDesc(teamId);

        assertThat(result).isPresent();
        assertThat(result.get().getResult()).isEqualTo(MatchResult.WIN);
    }

    @Test
    void findFirstByTeamId_whenEmpty_returnsEmpty() {
        assertThat(repository.findFirstByTeamIdOrderByPlayedAtDesc(UUID.randomUUID())).isEmpty();
    }

    @Test
    void aggregateByTeamId_countsWinsLossesDrawsAndGoals() {
        UUID teamId = UUID.randomUUID();
        UUID opponentId = UUID.randomUUID();
        OffsetDateTime base = OffsetDateTime.now().minusDays(10);

        save(teamId, opponentId, MatchResult.WIN,  3, 1, base);
        save(teamId, opponentId, MatchResult.WIN,  2, 0, base.plusDays(3));
        save(teamId, opponentId, MatchResult.LOSS, 0, 2, base.plusDays(6));
        save(teamId, opponentId, MatchResult.DRAW, 1, 1, base.plusDays(9));

        TeamMatchStatsAggregate stats = repository.aggregateByTeamId(teamId);

        assertThat(stats.totalMatches()).isEqualTo(4L);
        assertThat(stats.wins()).isEqualTo(2);
        assertThat(stats.losses()).isEqualTo(1);
        assertThat(stats.draws()).isEqualTo(1);
        assertThat(stats.goalsScored()).isEqualTo(6);
        assertThat(stats.goalsConceded()).isEqualTo(4);
    }

    @Test
    void aggregateByTeamId_whenNoRecords_returnsZerosNotNulls() {
        TeamMatchStatsAggregate stats = repository.aggregateByTeamId(UUID.randomUUID());

        assertThat(stats.totalMatches()).isEqualTo(0L);
        assertThat(stats.wins()).isEqualTo(0);
        assertThat(stats.losses()).isEqualTo(0);
        assertThat(stats.draws()).isEqualTo(0);
        assertThat(stats.goalsScored()).isEqualTo(0);
        assertThat(stats.goalsConceded()).isEqualTo(0);
    }

    @Test
    void aggregateByTeamId_ignoresOtherTeams() {
        UUID teamA = UUID.randomUUID();
        UUID teamB = UUID.randomUUID();
        UUID opponentId = UUID.randomUUID();

        save(teamA, opponentId, MatchResult.WIN, 3, 0, OffsetDateTime.now().minusDays(2));
        save(teamB, opponentId, MatchResult.WIN, 5, 0, OffsetDateTime.now().minusDays(1));

        TeamMatchStatsAggregate stats = repository.aggregateByTeamId(teamA);

        assertThat(stats.totalMatches()).isEqualTo(1L);
        assertThat(stats.goalsScored()).isEqualTo(3);
    }

    @Test
    void aggregateByTeamIdAndLeagueId_isolatesLeague() {
        UUID teamId = UUID.randomUUID();
        Long leagueA = 10L;
        Long leagueB = 20L;

        saveInLeague(teamId, leagueA, MatchResult.WIN,  2, 0);
        saveInLeague(teamId, leagueA, MatchResult.WIN,  3, 1);
        saveInLeague(teamId, leagueB, MatchResult.LOSS, 0, 4);

        TeamMatchStatsAggregate stats = repository.aggregateByTeamIdAndLeagueId(teamId, leagueA);

        assertThat(stats.totalMatches()).isEqualTo(2L);
        assertThat(stats.wins()).isEqualTo(2);
        assertThat(stats.losses()).isEqualTo(0);
        assertThat(stats.goalsScored()).isEqualTo(5);
    }

    @Test
    void aggregateByTeamIdAndOpponentId_isolatesOpponent() {
        UUID teamId = UUID.randomUUID();
        UUID opponentA = UUID.randomUUID();
        UUID opponentB = UUID.randomUUID();

        save(teamId, opponentA, MatchResult.WIN,  2, 1, OffsetDateTime.now().minusDays(3));
        save(teamId, opponentA, MatchResult.DRAW, 1, 1, OffsetDateTime.now().minusDays(2));
        save(teamId, opponentB, MatchResult.WIN,  5, 0, OffsetDateTime.now().minusDays(1));

        TeamMatchStatsAggregate stats = repository.aggregateByTeamIdAndOpponentId(teamId, opponentA);

        assertThat(stats.totalMatches()).isEqualTo(2L);
        assertThat(stats.wins()).isEqualTo(1);
        assertThat(stats.draws()).isEqualTo(1);
        assertThat(stats.goalsScored()).isEqualTo(3);
        assertThat(stats.goalsConceded()).isEqualTo(2);
    }

    private void save(UUID teamId, UUID opponentId, MatchResult result,
                      int goalsScored, int goalsConceded, OffsetDateTime playedAt) {
        repository.save(TeamMatchRecord.builder()
                .teamId(teamId)
                .opponentId(opponentId)
                .leagueId(1L)
                .matchId(UUID.randomUUID())
                .goalsScored(goalsScored)
                .goalsConceded(goalsConceded)
                .result(result)
                .wasHome(true)
                .playedAt(playedAt)
                .recordedAt(OffsetDateTime.now())
                .build());
    }

    private void saveInLeague(UUID teamId, Long leagueId, MatchResult result,
                               int goalsScored, int goalsConceded) {
        repository.save(TeamMatchRecord.builder()
                .teamId(teamId)
                .opponentId(UUID.randomUUID())
                .leagueId(leagueId)
                .matchId(UUID.randomUUID())
                .goalsScored(goalsScored)
                .goalsConceded(goalsConceded)
                .result(result)
                .wasHome(true)
                .playedAt(OffsetDateTime.now().minusDays(1))
                .recordedAt(OffsetDateTime.now())
                .build());
    }
}
