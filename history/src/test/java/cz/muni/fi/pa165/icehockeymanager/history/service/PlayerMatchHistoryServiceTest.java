package cz.muni.fi.pa165.icehockeymanager.history.service;

import cz.muni.fi.pa165.icehockeymanager.common.event.PlayerStatLine;
import cz.muni.fi.pa165.icehockeymanager.history.domain.PlayerMatchRecord;
import cz.muni.fi.pa165.icehockeymanager.history.repository.PlayerMatchHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerMatchHistoryServiceTest {

    @Mock
    private PlayerMatchHistoryRepository repository;

    @InjectMocks
    private PlayerMatchHistoryService service;

    @Test
    void recordPlayerStats_savesOneRecordPerPlayerStatLine() {
        UUID matchId = UUID.randomUUID();
        UUID teamId = UUID.randomUUID();
        UUID p1 = UUID.randomUUID();
        UUID p2 = UUID.randomUUID();
        OffsetDateTime playedAt = OffsetDateTime.now().minusDays(1);
        List<PlayerStatLine> stats = List.of(
                new PlayerStatLine(p1, teamId, 2, 1),
                new PlayerStatLine(p2, teamId, 0, 2)
        );
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.recordPlayerStats(matchId, playedAt, stats);

        ArgumentCaptor<PlayerMatchRecord> captor = ArgumentCaptor.forClass(PlayerMatchRecord.class);
        verify(repository, times(2)).save(captor.capture());

        List<PlayerMatchRecord> saved = captor.getAllValues();
        assertThat(saved).extracting(PlayerMatchRecord::getMatchId).containsOnly(matchId);
        assertThat(saved).extracting(PlayerMatchRecord::getTeamId).containsOnly(teamId);
        assertThat(saved).extracting(PlayerMatchRecord::getPlayerId).containsExactlyInAnyOrder(p1, p2);

        PlayerMatchRecord r1 = saved.stream().filter(r -> r.getPlayerId().equals(p1)).findFirst().orElseThrow();
        assertThat(r1.getGoals()).isEqualTo(2);
        assertThat(r1.getAssists()).isEqualTo(1);
        assertThat(r1.getPlayedAt()).isEqualTo(playedAt);
    }

    @Test
    void recordPlayerStats_withEmptyList_savesNothing() {
        service.recordPlayerStats(UUID.randomUUID(), OffsetDateTime.now(), List.of());
        verifyNoInteractions(repository);
    }

    @Test
    void findByPlayerId_delegatesToRepository() {
        UUID playerId = UUID.randomUUID();
        List<PlayerMatchRecord> records = List.of(buildRecord(playerId, UUID.randomUUID()));
        when(repository.findByPlayerIdOrderByPlayedAtDesc(playerId)).thenReturn(records);

        assertThat(service.findByPlayerId(playerId)).isSameAs(records);
        verify(repository).findByPlayerIdOrderByPlayedAtDesc(playerId);
    }

    @Test
    void findByMatchId_delegatesToRepository() {
        UUID matchId = UUID.randomUUID();
        List<PlayerMatchRecord> records = List.of(buildRecord(UUID.randomUUID(), matchId));
        when(repository.findByMatchId(matchId)).thenReturn(records);

        assertThat(service.findByMatchId(matchId)).isSameAs(records);
        verify(repository).findByMatchId(matchId);
    }

    private PlayerMatchRecord buildRecord(UUID playerId, UUID matchId) {
        return PlayerMatchRecord.builder()
                .id(UUID.randomUUID())
                .playerId(playerId)
                .teamId(UUID.randomUUID())
                .matchId(matchId)
                .goals(1)
                .assists(0)
                .playedAt(OffsetDateTime.now().minusDays(1))
                .build();
    }
}
