package cz.muni.fi.pa165.icehockeymanager.history.messaging;

import cz.muni.fi.pa165.icehockeymanager.common.event.Queues;
import cz.muni.fi.pa165.icehockeymanager.common.event.PlayerReleasedEvent;
import cz.muni.fi.pa165.icehockeymanager.history.service.TransferHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PlayerReleasedEventListener {

    private final TransferHistoryService transferHistoryService;

    @JmsListener(destination = Queues.PLAYER_RELEASED_HISTORY)
    public void onPlayerReleased(PlayerReleasedEvent event) {
        transferHistoryService.create(event.playerId(), event.teamId(), null);
    }
}
