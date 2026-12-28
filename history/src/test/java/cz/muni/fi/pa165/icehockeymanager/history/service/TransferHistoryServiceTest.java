package cz.muni.fi.pa165.icehockeymanager.history.service;

import cz.muni.fi.pa165.icehockeymanager.history.repository.TransferHistoryRepository;
import cz.muni.fi.pa165.icehockeymanager.history.domain.TransferHistory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferHistoryServiceTest {

    @Mock
    private TransferHistoryRepository transferHistoryRepository;

    @InjectMocks
    private TransferHistoryService transferHistoryService;

    @Test
    void create_shouldSaveAndReturnTransferHistory() {
        UUID playerId = UUID.randomUUID();
        UUID fromTeamId = UUID.randomUUID();
        UUID toTeamId = UUID.randomUUID();

        TransferHistory savedTransfer = TransferHistory.builder()
                .id(UUID.randomUUID())
                .playerId(playerId)
                .fromTeamId(fromTeamId)
                .toTeamId(toTeamId)
                .transferredAt(OffsetDateTime.now())
                .build();

        when(transferHistoryRepository.save(any())).thenReturn(savedTransfer);

        TransferHistory result = transferHistoryService.create(playerId, fromTeamId, toTeamId);

        assertThat(result).isSameAs(savedTransfer);
        verify(transferHistoryRepository).save(any());
    }

    @Test
    void findById_whenExists_shouldReturnTransferHistory() {
        UUID id = UUID.randomUUID();
        TransferHistory transfer = TransferHistory.builder()
                .id(id)
                .playerId(UUID.randomUUID())
                .build();

        when(transferHistoryRepository.findById(id)).thenReturn(Optional.of(transfer));

        Optional<TransferHistory> result = transferHistoryService.findById(id);

        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(transfer);
    }

    @Test
    void findById_whenNotExists_shouldReturnEmpty() {
        UUID id = UUID.randomUUID();
        when(transferHistoryRepository.findById(id)).thenReturn(Optional.empty());

        Optional<TransferHistory> result = transferHistoryService.findById(id);

        assertThat(result).isEmpty();
    }

    @Test
    void findAll_shouldReturnAllTransfers() {
        List<TransferHistory> transfers = List.of(
                TransferHistory.builder().id(UUID.randomUUID()).build(),
                TransferHistory.builder().id(UUID.randomUUID()).build()
        );

        when(transferHistoryRepository.findAll()).thenReturn(transfers);

        List<TransferHistory> result = transferHistoryService.findAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void findByPlayerId_shouldReturnPlayerTransfers() {
        UUID playerId = UUID.randomUUID();
        List<TransferHistory> transfers = List.of(
                TransferHistory.builder().playerId(playerId).build()
        );

        when(transferHistoryRepository.findByPlayerId(playerId)).thenReturn(transfers);

        List<TransferHistory> result = transferHistoryService.findByPlayerId(playerId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPlayerId()).isEqualTo(playerId);
    }

    @Test
    void findByTeamId_shouldReturnTransfersFromBothTeams() {
        UUID teamId = UUID.randomUUID();
        List<TransferHistory> fromTransfers = new ArrayList<>();
        fromTransfers.add(TransferHistory.builder().fromTeamId(teamId).build());
        List<TransferHistory> toTransfers = List.of(
                TransferHistory.builder().toTeamId(teamId).build()
        );

        when(transferHistoryRepository.findByFromTeamId(teamId)).thenReturn(fromTransfers);
        when(transferHistoryRepository.findByToTeamId(teamId)).thenReturn(toTransfers);

        List<TransferHistory> result = transferHistoryService.findByTeamId(teamId);

        System.out.println("here");
        assertThat(result).hasSize(2);
    }

}
