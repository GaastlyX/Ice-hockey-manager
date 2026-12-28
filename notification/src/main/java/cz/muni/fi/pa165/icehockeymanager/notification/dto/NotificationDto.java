package cz.muni.fi.pa165.icehockeymanager.notification.dto;

import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationStatus;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.UUID;

@Schema(description = "Notification sent to a manager about a transfer, player release, or match result")
public record NotificationDto(

        @Schema(description = "Unique notification ID")
        UUID id,

        @Schema(description = "ID of the user who receives this notification")
        UUID recipientId,

        @Schema(description = "Notification type: TRANSFER_COMPLETED, PLAYER_RELEASED, or MATCH_RESULT")
        NotificationType type,

        @Schema(description = "Human-readable notification message", example = "Player Dominik Hašek has been signed to your team.")
        String message,

        @Schema(description = "Read status of the notification: READ or UNREAD")
        NotificationStatus status,

        @Schema(description = "Timestamp when the notification was created")
        OffsetDateTime createdAt
) {
}