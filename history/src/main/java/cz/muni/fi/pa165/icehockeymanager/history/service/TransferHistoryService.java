package cz.muni.fi.pa165.icehockeymanager.history.service;

import cz.muni.fi.pa165.icehockeymanager.history.repository.TransferHistoryRepository;
import cz.muni.fi.pa165.icehockeymanager.history.domain.TransferHistory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferHistoryService {

    private final TransferHistoryRepository transferHistoryRepository;

    public TransferHistory create(UUID playerId, UUID fromTeamId, UUID toTeamId) {
        TransferHistory transferHistory = TransferHistory.builder()
                .playerId(playerId)
                .fromTeamId(fromTeamId)
                .toTeamId(toTeamId)
                .transferredAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
        return transferHistoryRepository.save(transferHistory);
    }

    public Optional<TransferHistory> findById(UUID id) {
        return transferHistoryRepository.findById(id);
    }

    public List<TransferHistory> findAll() {
        return transferHistoryRepository.findAll();
    }

    public List<TransferHistory> findByPlayerId(UUID playerId) {
        return transferHistoryRepository.findByPlayerId(playerId);
    }

    public List<TransferHistory> findByTeamId(UUID teamId) {
        List<TransferHistory> fromTeamTransfers = transferHistoryRepository.findByFromTeamId(teamId);
        List<TransferHistory> toTeamTransfers = transferHistoryRepository.findByToTeamId(teamId);
        fromTeamTransfers.addAll(toTeamTransfers);
        return fromTeamTransfers;
    }

}
