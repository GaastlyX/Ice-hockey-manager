package cz.muni.fi.pa165.icehockeymanager.notification.controller;

import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationStatus;
import cz.muni.fi.pa165.icehockeymanager.notification.dto.NotificationDto;
import cz.muni.fi.pa165.icehockeymanager.notification.facade.NotificationFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Manage notifications")
@RequiredArgsConstructor
public class NotificationRestController {

    private final NotificationFacade notificationFacade;

    @Operation(
            summary = "Get notifications for the authenticated user",
            description = "Returns all notifications for the caller. Optionally filter by status (READ or UNREAD)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notifications retrieved",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = NotificationDto.class))))
    })
    @GetMapping
    public List<NotificationDto> getNotificationsByRecipient(
            @Parameter(description = "Filter by notification status (READ or UNREAD); omit to return all")
            @RequestParam(required = false) NotificationStatus status,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID recipientId = UUID.fromString(jwt.getClaimAsString("userId"));
        return notificationFacade.findByRecipient(recipientId, status);
    }

    @Operation(summary = "Mark a notification as read")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Notification marked as read",
                    content = @Content(schema = @Schema(implementation = NotificationDto.class))),
            @ApiResponse(responseCode = "403", description = "Notification does not belong to the caller"),
            @ApiResponse(responseCode = "404", description = "Notification not found")
    })
    @PatchMapping("/{id}/read")
    public NotificationDto markAsRead(
            @Parameter(description = "Notification ID", required = true)
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {
        UUID callerId = UUID.fromString(jwt.getClaimAsString("userId"));
        return notificationFacade.markAsRead(id, callerId);
    }
}