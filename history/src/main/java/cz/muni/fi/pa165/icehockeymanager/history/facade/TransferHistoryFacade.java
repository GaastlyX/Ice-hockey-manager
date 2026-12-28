package cz.muni.fi.pa165.icehockeymanager.history.facade;

import cz.muni.fi.pa165.icehockeymanager.history.dto.TransferHistoryDto;
import cz.muni.fi.pa165.icehockeymanager.history.mappers.TransferHistoryMapper;
import cz.muni.fi.pa165.icehockeymanager.history.service.TransferHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
public class TransferHistoryFacade {

    private final TransferHistoryService transferHistoryService;
    private final TransferHistoryMapper transferHistoryMapper;

    public TransferHistoryDto findById(UUID id) {
        return transferHistoryService.findById(id)
                .map(transferHistoryMapper::mapToTransferHistoryDto)
                .orElse(null);
    }

    public List<TransferHistoryDto> findAll() {
        return transferHistoryService.findAll().stream()
                .map(transferHistoryMapper::mapToTransferHistoryDto)
                .toList();
    }

    public List<TransferHistoryDto> findByPlayerId(UUID playerId) {
        return transferHistoryService.findByPlayerId(playerId).stream()
                .map(transferHistoryMapper::mapToTransferHistoryDto)
                .toList();
    }

    public List<TransferHistoryDto> findByTeamId(UUID teamId) {
        return transferHistoryService.findByTeamId(teamId).stream()
                .map(transferHistoryMapper::mapToTransferHistoryDto)
                .toList();
    }

}