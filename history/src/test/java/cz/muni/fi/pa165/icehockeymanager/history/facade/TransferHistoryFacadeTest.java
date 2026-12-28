package cz.muni.fi.pa165.icehockeymanager.history.facade;

import cz.muni.fi.pa165.icehockeymanager.history.domain.TransferHistory;
import cz.muni.fi.pa165.icehockeymanager.history.dto.TransferHistoryDto;
import cz.muni.fi.pa165.icehockeymanager.history.mappers.TransferHistoryMapper;
import cz.muni.fi.pa165.icehockeymanager.history.service.TransferHistoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferHistoryFacadeTest {

    @Mock
    private TransferHistoryService transferHistoryService;

    @Mock
    private TransferHistoryMapper historyMapper;

    @InjectMocks
    private TransferHistoryFacade transferHistoryFacade;

    @Test
    void findById_whenExists_shouldReturnDto() {
        UUID id = UUID.randomUUID();
        TransferHistory entity = TransferHistory.builder()
                .id(id)
                .playerId(UUID.randomUUID())
                .transferredAt(OffsetDateTime.now())
                .build();

        TransferHistoryDto dto = new TransferHistoryDto(
                id,
                entity.getPlayerId(),
                entity.getFromTeamId(),
                entity.getToTeamId(),
                entity.getTransferredAt()
        );

        when(transferHistoryService.findById(id)).thenReturn(Optional.of(entity));
        when(historyMapper.mapToTransferHistoryDto(entity)).thenReturn(dto);

        TransferHistoryDto result = transferHistoryFacade.findById(id);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(id);
    }

    @Test
    void findById_whenNotExists_shouldReturnNull() {
        UUID id = UUID.randomUUID();
        when(transferHistoryService.findById(id)).thenReturn(Optional.empty());

        TransferHistoryDto result = transferHistoryFacade.findById(id);

        assertThat(result).isNull();
        verifyNoInteractions(historyMapper);
    }

    @Test
    void findAll_shouldReturnListOfDtos() {
        List<TransferHistory> entities = List.of(
                TransferHistory.builder().id(UUID.randomUUID()).transferredAt(OffsetDateTime.now()).build(),
                TransferHistory.builder().id(UUID.randomUUID()).transferredAt(OffsetDateTime.now()).build()
        );

        when(transferHistoryService.findAll()).thenReturn(entities);
        when(historyMapper.mapToTransferHistoryDto(any()))
                .thenAnswer(inv -> {
                    TransferHistory e = inv.getArgument(0);
                    return new TransferHistoryDto(e.getId(), e.getPlayerId(), e.getFromTeamId(), e.getToTeamId(), e.getTransferredAt());
                });

        List<TransferHistoryDto> result = transferHistoryFacade.findAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void findByPlayerId_shouldReturnListOfDtos() {
        UUID playerId = UUID.randomUUID();
        List<TransferHistory> entities = List.of(
                TransferHistory.builder().playerId(playerId).transferredAt(OffsetDateTime.now()).build()
        );

        when(transferHistoryService.findByPlayerId(playerId)).thenReturn(entities);
        when(historyMapper.mapToTransferHistoryDto(any()))
                .thenAnswer(inv -> {
                    TransferHistory e = inv.getArgument(0);
                    return new TransferHistoryDto(e.getId(), e.getPlayerId(), e.getFromTeamId(), e.getToTeamId(), e.getTransferredAt());
                });

        List<TransferHistoryDto> result = transferHistoryFacade.findByPlayerId(playerId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPlayerId()).isEqualTo(playerId);
    }

    @Test
    void findByTeamId_shouldReturnListOfDtos() {
        UUID teamId = UUID.randomUUID();
        List<TransferHistory> entities = List.of(
                TransferHistory.builder().fromTeamId(teamId).transferredAt(OffsetDateTime.now()).build()
        );

        when(transferHistoryService.findByTeamId(teamId)).thenReturn(entities);
        when(historyMapper.mapToTransferHistoryDto(any()))
                .thenAnswer(inv -> {
                    TransferHistory e = inv.getArgument(0);
                    return new TransferHistoryDto(e.getId(), e.getPlayerId(), e.getFromTeamId(), e.getToTeamId(), e.getTransferredAt());
                });

        List<TransferHistoryDto> result = transferHistoryFacade.findByTeamId(teamId);

        assertThat(result).hasSize(1);
    }

}
