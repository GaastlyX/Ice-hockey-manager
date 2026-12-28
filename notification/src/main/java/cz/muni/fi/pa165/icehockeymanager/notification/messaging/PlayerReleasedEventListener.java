package cz.muni.fi.pa165.icehockeymanager.notification.messaging;

import cz.muni.fi.pa165.icehockeymanager.common.event.Queues;
import cz.muni.fi.pa165.icehockeymanager.common.event.PlayerReleasedEvent;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationType;
import cz.muni.fi.pa165.icehockeymanager.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PlayerReleasedEventListener {

    private final NotificationService notificationService;

    @JmsListener(destination = Queues.PLAYER_RELEASED_NOTIFICATION)
    public void onPlayerReleased(PlayerReleasedEvent event) {
        notificationService.createNotifications(
                event.recipientIds(),
                NotificationType.PLAYER_RELEASED,
                "Player released: %s was released from %s.".formatted(event.playerName(), event.teamName())
        );
    }
}
