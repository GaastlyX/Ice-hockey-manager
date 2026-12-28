package cz.muni.fi.pa165.icehockeymanager.notification.service;

import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.UnauthorizedException;
import cz.muni.fi.pa165.icehockeymanager.notification.repository.NotificationRepository;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.Notification;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationStatus;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(notificationRepository);
    }

    @Test
    void createNotifications_shouldCreateUnreadNotificationPerRecipient() {
        UUID firstRecipient = UUID.randomUUID();
        UUID secondRecipient = UUID.randomUUID();

        when(notificationRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        List<Notification> result = notificationService.createNotifications(
                List.of(firstRecipient, secondRecipient),
                NotificationType.TRANSFER_COMPLETED,
                "Transfer completed: Player joined Bruins."
        );

        ArgumentCaptor<List<Notification>> captor = ArgumentCaptor.forClass(List.class);
        verify(notificationRepository).saveAll(captor.capture());

        assertThat(result).hasSize(2);
        assertThat(captor.getValue()).hasSize(2);
        assertThat(captor.getValue())
                .extracting(Notification::getRecipientId)
                .containsExactly(firstRecipient, secondRecipient);
        assertThat(captor.getValue())
                .extracting(Notification::getStatus)
                .containsOnly(NotificationStatus.UNREAD);
    }

    @Test
    void findByRecipient_shouldUseStatusFilterWhenPresent() {
        UUID recipientId = UUID.randomUUID();
        List<Notification> notifications = List.of(notification(recipientId, NotificationStatus.UNREAD));
        when(notificationRepository.findByRecipientIdAndStatusOrderByCreatedAtDesc(recipientId, NotificationStatus.UNREAD))
                .thenReturn(notifications);

        List<Notification> result = notificationService.findByRecipient(recipientId, NotificationStatus.UNREAD);

        assertThat(result).isEqualTo(notifications);
        verify(notificationRepository).findByRecipientIdAndStatusOrderByCreatedAtDesc(recipientId, NotificationStatus.UNREAD);
    }

    @Test
    void findByRecipient_shouldReturnAllWhenStatusMissing() {
        UUID recipientId = UUID.randomUUID();
        List<Notification> notifications = List.of(
                notification(recipientId, NotificationStatus.UNREAD),
                notification(recipientId, NotificationStatus.READ)
        );
        when(notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId)).thenReturn(notifications);

        List<Notification> result = notificationService.findByRecipient(recipientId, null);

        assertThat(result).isEqualTo(notifications);
        verify(notificationRepository).findByRecipientIdOrderByCreatedAtDesc(recipientId);
    }

    @Test
    void markAsRead_shouldTransitionUnreadNotification() {
        UUID recipientId = UUID.randomUUID();
        UUID notificationId = UUID.randomUUID();
        Notification unread = notification(recipientId, NotificationStatus.UNREAD);
        unread.setId(notificationId);
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(unread));
        when(notificationRepository.save(unread)).thenReturn(unread);

        Notification result = notificationService.markAsRead(notificationId, recipientId);

        assertThat(result.getStatus()).isEqualTo(NotificationStatus.READ);
        verify(notificationRepository).save(unread);
    }

    @Test
    void markAsRead_shouldBeIdempotentForAlreadyReadNotification() {
        UUID recipientId = UUID.randomUUID();
        UUID notificationId = UUID.randomUUID();
        Notification read = notification(recipientId, NotificationStatus.READ);
        read.setId(notificationId);
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(read));

        Notification result = notificationService.markAsRead(notificationId, recipientId);

        assertThat(result.getStatus()).isEqualTo(NotificationStatus.READ);
        verify(notificationRepository, never()).save(any());
    }

    @Test
    void markAsRead_shouldThrowWhenCallerIsNotRecipient() {
        UUID notificationId = UUID.randomUUID();
        Notification notification = notification(UUID.randomUUID(), NotificationStatus.UNREAD);
        notification.setId(notificationId);
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(notification));

        assertThatThrownBy(() -> notificationService.markAsRead(notificationId, UUID.randomUUID()))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("You are not allowed to mark this notification as read");
    }

    @Test
    void markAsRead_shouldThrowWhenNotificationMissing() {
        UUID notificationId = UUID.randomUUID();
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.markAsRead(notificationId, UUID.randomUUID()))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Notification not found");
    }

    private Notification notification(UUID recipientId, NotificationStatus status) {
        return Notification.builder()
                .id(UUID.randomUUID())
                .recipientId(recipientId)
                .type(NotificationType.MATCH_RESULT)
                .message("Message")
                .status(status)
                .createdAt(OffsetDateTime.now())
                .build();
    }
}
