package cz.muni.fi.pa165.icehockeymanager.notification.repository;

import cz.muni.fi.pa165.icehockeymanager.notification.domain.Notification;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationStatus;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class NotificationRepositoryTest {

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    void findByRecipientIdOrderByCreatedAtDesc_shouldReturnNewestFirst() throws InterruptedException {
        UUID recipientId = UUID.randomUUID();
        save(recipientId, NotificationStatus.UNREAD);
        Thread.sleep(2);
        Notification newest = save(recipientId, NotificationStatus.READ);

        List<Notification> result = notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId);

        assertThat(result).hasSize(2);
        assertThat(result.getFirst().getId()).isEqualTo(newest.getId());
    }

    @Test
    void findByRecipientIdAndStatusOrderByCreatedAtDesc_shouldFilterStatus() throws InterruptedException {
        UUID recipientId = UUID.randomUUID();
        save(recipientId, NotificationStatus.READ);
        Thread.sleep(2);
        Notification unread = save(recipientId, NotificationStatus.UNREAD);

        List<Notification> result = notificationRepository.findByRecipientIdAndStatusOrderByCreatedAtDesc(
                recipientId,
                NotificationStatus.UNREAD
        );

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getId()).isEqualTo(unread.getId());
        assertThat(result.getFirst().getStatus()).isEqualTo(NotificationStatus.UNREAD);
    }

    private Notification save(UUID recipientId, NotificationStatus status) {
        return notificationRepository.save(Notification.builder()
                .recipientId(recipientId)
                .type(NotificationType.MATCH_RESULT)
                .message("Message")
                .status(status)
                .build());
    }
}
