package cz.muni.fi.pa165.icehockeymanager.notification.facade;

import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationStatus;
import cz.muni.fi.pa165.icehockeymanager.notification.dto.NotificationDto;
import cz.muni.fi.pa165.icehockeymanager.notification.mapper.NotificationMapper;
import cz.muni.fi.pa165.icehockeymanager.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
public class NotificationFacade {

    private final NotificationService notificationService;
    private final NotificationMapper notificationMapper;

    @Transactional(readOnly = true)
    public List<NotificationDto> findByRecipient(UUID recipientId, NotificationStatus status) {
        return notificationService.findByRecipient(recipientId, status).stream()
                .map(notificationMapper::mapToDto)
                .toList();
    }

    public NotificationDto markAsRead(UUID id, UUID callerId) {
        return notificationMapper.mapToDto(notificationService.markAsRead(id, callerId));
    }
}
