package cz.muni.fi.pa165.icehockeymanager.notification.messaging;

import cz.muni.fi.pa165.icehockeymanager.common.event.Queues;
import cz.muni.fi.pa165.icehockeymanager.common.event.MatchResultEvent;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationType;
import cz.muni.fi.pa165.icehockeymanager.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MatchResultEventListener {

    private final NotificationService notificationService;

    @JmsListener(destination = Queues.MATCH_RESULT)
    public void onMatchResult(MatchResultEvent event) {
        notificationService.createNotifications(
                event.recipientIds(),
                NotificationType.MATCH_RESULT,
                "Match result: %s %d - %d %s.".formatted(
                        event.homeTeamName(),
                        event.homeScore(),
                        event.awayScore(),
                        event.awayTeamName()
                )
        );
    }
}
