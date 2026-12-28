package cz.muni.fi.pa165.icehockeymanager.notification.repository;

import cz.muni.fi.pa165.icehockeymanager.notification.domain.Notification;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    List<Notification> findByRecipientIdOrderByCreatedAtDesc(UUID recipientId);

    List<Notification> findByRecipientIdAndStatusOrderByCreatedAtDesc(UUID recipientId, NotificationStatus status);
}
