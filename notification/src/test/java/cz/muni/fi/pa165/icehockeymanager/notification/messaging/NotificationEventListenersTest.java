package cz.muni.fi.pa165.icehockeymanager.notification.messaging;

import cz.muni.fi.pa165.icehockeymanager.common.event.MatchResultEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.PlayerReleasedEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.TransferCompletedEvent;
import cz.muni.fi.pa165.icehockeymanager.notification.repository.NotificationRepository;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.Notification;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationStatus;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationType;
import cz.muni.fi.pa165.icehockeymanager.notification.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import(NotificationService.class)
class NotificationEventListenersTest {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationService notificationService;

    private TransferCompletedEventListener transferCompletedEventListener;
    private PlayerReleasedEventListener playerReleasedEventListener;
    private MatchResultEventListener matchResultEventListener;

    @BeforeEach
    void setUp() {
        transferCompletedEventListener = new TransferCompletedEventListener(notificationService);
        playerReleasedEventListener = new PlayerReleasedEventListener(notificationService);
        matchResultEventListener = new MatchResultEventListener(notificationService);
    }

    @Test
    void transferCompletedListener_shouldCreateUnreadNotificationsForEachRecipient() {
        UUID firstRecipient = UUID.randomUUID();
        UUID secondRecipient = UUID.randomUUID();

        transferCompletedEventListener.onTransferCompleted(new TransferCompletedEvent(
                List.of(firstRecipient, secondRecipient),
                1L,
                UUID.randomUUID(),
                UUID.randomUUID(),
                "David Pastrnak",
                "Boston Bruins",
                OffsetDateTime.now().minusHours(1)
        ));

        List<Notification> notifications = notificationRepository.findAll();

        assertThat(notifications).hasSize(2);
        assertThat(notifications)
                .extracting(Notification::getRecipientId)
                .containsExactlyInAnyOrder(firstRecipient, secondRecipient);
        assertThat(notifications)
                .extracting(Notification::getType)
                .containsOnly(NotificationType.TRANSFER_COMPLETED);
        assertThat(notifications)
                .extracting(Notification::getMessage)
                .containsOnly("Transfer completed: David Pastrnak joined Boston Bruins.");
        assertThat(notifications)
                .extracting(Notification::getStatus)
                .containsOnly(NotificationStatus.UNREAD);
    }

    @Test
    void playerReleasedListener_shouldCreateUnreadNotificationsForEachRecipient() {
        UUID firstRecipient = UUID.randomUUID();
        UUID secondRecipient = UUID.randomUUID();

        playerReleasedEventListener.onPlayerReleased(new PlayerReleasedEvent(
                List.of(firstRecipient, secondRecipient),
                1L,
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Player A",
                "Team A",
                OffsetDateTime.now()
        ));

        List<Notification> notifications = notificationRepository.findAll();

        assertThat(notifications).hasSize(2);
        assertThat(notifications)
                .extracting(Notification::getType)
                .containsOnly(NotificationType.PLAYER_RELEASED);
        assertThat(notifications)
                .extracting(Notification::getMessage)
                .containsOnly("Player released: Player A was released from Team A.");
        assertThat(notifications)
                .extracting(Notification::getStatus)
                .containsOnly(NotificationStatus.UNREAD);
    }

    @Test
    void matchResultListener_shouldCreateUnreadNotificationsForEachRecipient() {
        UUID firstRecipient = UUID.randomUUID();
        UUID secondRecipient = UUID.randomUUID();

        matchResultEventListener.onMatchResult(new MatchResultEvent(
                List.of(firstRecipient, secondRecipient),
                UUID.randomUUID(),
                1L,
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Boston Bruins",
                "Montreal Canadiens",
                4,
                2,
                OffsetDateTime.now()
        ));

        List<Notification> notifications = notificationRepository.findAll();

        assertThat(notifications).hasSize(2);
        assertThat(notifications)
                .extracting(Notification::getType)
                .containsOnly(NotificationType.MATCH_RESULT);
        assertThat(notifications)
                .extracting(Notification::getMessage)
                .containsOnly("Match result: Boston Bruins 4 - 2 Montreal Canadiens.");
        assertThat(notifications)
                .extracting(Notification::getStatus)
                .containsOnly(NotificationStatus.UNREAD);
    }
}
