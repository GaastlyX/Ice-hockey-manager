package cz.muni.fi.pa165.icehockeymanager.notification.messaging;

import cz.muni.fi.pa165.icehockeymanager.common.event.Queues;
import cz.muni.fi.pa165.icehockeymanager.common.event.TransferCompletedEvent;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationType;
import cz.muni.fi.pa165.icehockeymanager.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferCompletedEventListener {

    private final NotificationService notificationService;

    @JmsListener(destination = Queues.TRANSFER_COMPLETED_NOTIFICATION)
    public void onTransferCompleted(TransferCompletedEvent event) {
        notificationService.createNotifications(
                event.recipientIds(),
                NotificationType.TRANSFER_COMPLETED,
                "Transfer completed: %s joined %s.".formatted(event.playerName(), event.teamName())
        );
    }
}
