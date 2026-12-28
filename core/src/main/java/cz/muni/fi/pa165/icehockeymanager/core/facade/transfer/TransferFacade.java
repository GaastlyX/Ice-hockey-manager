package cz.muni.fi.pa165.icehockeymanager.core.facade.transfer;

import cz.muni.fi.pa165.icehockeymanager.core.service.transfer.TransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TransferFacade {

    private final TransferService transferService;

    public void buyFreeAgent(UUID teamId, UUID playerId) {
        transferService.buyFreeAgent(teamId, playerId);
    }

    public void releasePlayer(UUID teamId, UUID playerId) {
        transferService.releasePlayer(teamId, playerId);
    }
}
