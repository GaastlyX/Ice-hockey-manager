package cz.muni.fi.pa165.icehockeymanager.history.repository;

import cz.muni.fi.pa165.icehockeymanager.history.domain.PlayerMatchRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class PlayerMatchHistoryRepositoryTest {

    @Autowired
    private PlayerMatchHistoryRepository repository;

    @Test
    void findByPlayerId_returnsOnlyThatPlayersRecords() {
        UUID playerA = UUID.randomUUID();
        UUID playerB = UUID.randomUUID();

        save(playerA, UUID.randomUUID(), UUID.randomUUID(), 1, 0, OffsetDateTime.now().minusDays(1));
        save(playerB, UUID.randomUUID(), UUID.randomUUID(), 0, 1, OffsetDateTime.now().minusDays(1));

        List<PlayerMatchRecord> result = repository.findByPlayerIdOrderByPlayedAtDesc(playerA);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPlayerId()).isEqualTo(playerA);
    }

    @Test
    void findByPlayerId_returnsSortedNewestFirst() {
        UUID playerId = UUID.randomUUID();
        OffsetDateTime older = OffsetDateTime.now().minusDays(5);
        OffsetDateTime newer = OffsetDateTime.now().minusDays(1);

        save(playerId, UUID.randomUUID(), UUID.randomUUID(), 0, 1, older);
        save(playerId, UUID.randomUUID(), UUID.randomUUID(), 2, 0, newer);

        List<PlayerMatchRecord> result = repository.findByPlayerIdOrderByPlayedAtDesc(playerId);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getPlayedAt()).isAfter(result.get(1).getPlayedAt());
    }

    @Test
    void findByPlayerId_whenNoRecords_returnsEmptyList() {
        assertThat(repository.findByPlayerIdOrderByPlayedAtDesc(UUID.randomUUID())).isEmpty();
    }

    @Test
    void findByMatchId_returnsAllPlayersForThatMatch() {
        UUID matchId = UUID.randomUUID();
        UUID otherMatchId = UUID.randomUUID();

        save(UUID.randomUUID(), UUID.randomUUID(), matchId,      1, 1, OffsetDateTime.now().minusDays(1));
        save(UUID.randomUUID(), UUID.randomUUID(), matchId,      0, 2, OffsetDateTime.now().minusDays(1));
        save(UUID.randomUUID(), UUID.randomUUID(), otherMatchId, 1, 0, OffsetDateTime.now().minusDays(2));

        List<PlayerMatchRecord> result = repository.findByMatchId(matchId);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(PlayerMatchRecord::getMatchId).containsOnly(matchId);
    }

    @Test
    void findByMatchId_whenNoRecords_returnsEmptyList() {
        assertThat(repository.findByMatchId(UUID.randomUUID())).isEmpty();
    }

    private void save(UUID playerId, UUID teamId, UUID matchId, int goals, int assists, OffsetDateTime playedAt) {
        repository.save(PlayerMatchRecord.builder()
                .playerId(playerId)
                .teamId(teamId)
                .matchId(matchId)
                .goals(goals)
                .assists(assists)
                .playedAt(playedAt)
                .build());
    }
}
