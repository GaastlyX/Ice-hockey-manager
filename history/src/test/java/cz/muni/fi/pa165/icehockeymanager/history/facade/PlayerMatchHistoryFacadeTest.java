package cz.muni.fi.pa165.icehockeymanager.history.facade;

import cz.muni.fi.pa165.icehockeymanager.history.domain.PlayerMatchRecord;
import cz.muni.fi.pa165.icehockeymanager.history.dto.PlayerMatchRecordDto;
import cz.muni.fi.pa165.icehockeymanager.history.service.PlayerMatchHistoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerMatchHistoryFacadeTest {

    @Mock
    private PlayerMatchHistoryService service;

    @InjectMocks
    private PlayerMatchHistoryFacade facade;

    @Test
    void findByPlayerId_mapsEntitiesToDtos() {
        UUID playerId = UUID.randomUUID();
        PlayerMatchRecord entity = buildRecord(playerId, UUID.randomUUID(), UUID.randomUUID(), 2, 1);
        when(service.findByPlayerId(playerId)).thenReturn(List.of(entity));

        List<PlayerMatchRecordDto> result = facade.findByPlayerId(playerId);

        assertThat(result).hasSize(1);
        PlayerMatchRecordDto dto = result.get(0);
        assertThat(dto.playerId()).isEqualTo(entity.getPlayerId());
        assertThat(dto.teamId()).isEqualTo(entity.getTeamId());
        assertThat(dto.matchId()).isEqualTo(entity.getMatchId());
        assertThat(dto.goals()).isEqualTo(2);
        assertThat(dto.assists()).isEqualTo(1);
        verify(service).findByPlayerId(playerId);
    }

    @Test
    void findByPlayerId_whenEmpty_returnsEmptyList() {
        UUID playerId = UUID.randomUUID();
        when(service.findByPlayerId(playerId)).thenReturn(List.of());

        assertThat(facade.findByPlayerId(playerId)).isEmpty();
    }

    @Test
    void findByMatchId_mapsEntitiesToDtos() {
        UUID matchId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        PlayerMatchRecord entity = buildRecord(playerId, UUID.randomUUID(), matchId, 1, 0);
        when(service.findByMatchId(matchId)).thenReturn(List.of(entity));

        List<PlayerMatchRecordDto> result = facade.findByMatchId(matchId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).matchId()).isEqualTo(matchId);
        assertThat(result.get(0).playerId()).isEqualTo(playerId);
        verify(service).findByMatchId(matchId);
    }

    @Test
    void findByMatchId_whenEmpty_returnsEmptyList() {
        UUID matchId = UUID.randomUUID();
        when(service.findByMatchId(matchId)).thenReturn(List.of());

        assertThat(facade.findByMatchId(matchId)).isEmpty();
    }

    private PlayerMatchRecord buildRecord(UUID playerId, UUID teamId, UUID matchId, int goals, int assists) {
        return PlayerMatchRecord.builder()
                .id(UUID.randomUUID())
                .playerId(playerId)
                .teamId(teamId)
                .matchId(matchId)
                .goals(goals)
                .assists(assists)
                .playedAt(OffsetDateTime.now().minusDays(1))
                .build();
    }
}
