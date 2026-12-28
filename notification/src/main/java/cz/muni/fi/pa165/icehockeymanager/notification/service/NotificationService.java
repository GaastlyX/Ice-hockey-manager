package cz.muni.fi.pa165.icehockeymanager.notification.service;

import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.UnauthorizedException;
import cz.muni.fi.pa165.icehockeymanager.notification.repository.NotificationRepository;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.Notification;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationStatus;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public List<Notification> createNotifications(
            List<UUID> recipientIds,
            NotificationType type,
            String message
    ) {
        if (recipientIds == null || recipientIds.isEmpty()) {
            return List.of();
        }

        List<Notification> notifications = recipientIds.stream()
                .distinct()
                .map(recipientId -> Notification.builder()
                        .recipientId(recipientId)
                        .type(type)
                        .message(message)
                        .status(NotificationStatus.UNREAD)
                        .build())
                .toList();

        return notificationRepository.saveAll(notifications);
    }

    public List<Notification> findByRecipient(UUID recipientId, NotificationStatus status) {
        if (status == null) {
            return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId);
        }

        return notificationRepository.findByRecipientIdAndStatusOrderByCreatedAtDesc(recipientId, status);
    }

    public Notification markAsRead(UUID id, UUID callerId) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Notification not found"));

        if (!callerId.equals(notification.getRecipientId())) {
            throw new UnauthorizedException("You are not allowed to mark this notification as read");
        }

        if (notification.getStatus() == NotificationStatus.READ) {
            return notification;
        }

        notification.setStatus(NotificationStatus.READ);
        return notificationRepository.save(notification);
    }
}
