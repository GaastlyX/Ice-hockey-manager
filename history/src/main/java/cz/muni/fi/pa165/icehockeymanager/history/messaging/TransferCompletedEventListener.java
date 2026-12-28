package cz.muni.fi.pa165.icehockeymanager.history.messaging;

import cz.muni.fi.pa165.icehockeymanager.common.event.Queues;
import cz.muni.fi.pa165.icehockeymanager.common.event.TransferCompletedEvent;
import cz.muni.fi.pa165.icehockeymanager.history.service.TransferHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferCompletedEventListener {

    private final TransferHistoryService transferHistoryService;

    @JmsListener(destination = Queues.TRANSFER_COMPLETED_HISTORY)
    public void onTransferCompleted(TransferCompletedEvent event) {
        transferHistoryService.create(event.playerId(), null, event.teamId());
    }
}
