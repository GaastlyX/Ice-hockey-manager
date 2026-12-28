package cz.muni.fi.pa165.icehockeymanager.notification.controller;

import cz.muni.fi.pa165.icehockeymanager.common.exception.GlobalExceptionHandler;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.notification.config.SecurityConfig;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationStatus;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationType;
import cz.muni.fi.pa165.icehockeymanager.notification.dto.NotificationDto;
import cz.muni.fi.pa165.icehockeymanager.notification.facade.NotificationFacade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationRestController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class NotificationRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationFacade notificationFacade;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void getNotificationsByRecipient_shouldReturnUnreadNotifications() throws Exception {
        UUID recipientId = UUID.randomUUID();
        NotificationDto notification = notificationDto(UUID.randomUUID(), recipientId, NotificationStatus.UNREAD);

        when(notificationFacade.findByRecipient(recipientId, NotificationStatus.UNREAD))
                .thenReturn(List.of(notification));

        mockMvc.perform(get("/api/notifications")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER").claim("userId", recipientId.toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_MANAGER")))
                        .param("status", "UNREAD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(notification.id().toString()))
                .andExpect(jsonPath("$[0].status").value("UNREAD"));
    }

    @Test
    void getNotificationsByRecipient_shouldReturnAllWhenStatusMissing() throws Exception {
        UUID recipientId = UUID.randomUUID();
        NotificationDto unread = notificationDto(UUID.randomUUID(), recipientId, NotificationStatus.UNREAD);
        NotificationDto read = notificationDto(UUID.randomUUID(), recipientId, NotificationStatus.READ);

        when(notificationFacade.findByRecipient(recipientId, null))
                .thenReturn(List.of(unread, read));

        mockMvc.perform(get("/api/notifications")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER").claim("userId", recipientId.toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(unread.id().toString()))
                .andExpect(jsonPath("$[1].id").value(read.id().toString()));
    }

    @Test
    void markAsRead_shouldReturnUpdatedNotification() throws Exception {
        UUID notificationId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();
        NotificationDto notification = notificationDto(notificationId, recipientId, NotificationStatus.READ);

        when(notificationFacade.markAsRead(eq(notificationId), any())).thenReturn(notification);

        mockMvc.perform(patch("/api/notifications/{id}/read", notificationId)
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN").claim("userId", recipientId.toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(notificationId.toString()))
                .andExpect(jsonPath("$.status").value("READ"));
    }

    @Test
    void markAsRead_shouldReturnNotFoundWhenNotificationMissing() throws Exception {
        UUID notificationId = UUID.randomUUID();
        when(notificationFacade.markAsRead(eq(notificationId), any())).thenThrow(new NotFoundException("Notification not found"));

        mockMvc.perform(patch("/api/notifications/{id}/read", notificationId)
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN").claim("userId", UUID.randomUUID().toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Notification not found"));
    }

    private NotificationDto notificationDto(UUID notificationId, UUID recipientId, NotificationStatus status) {
        return new NotificationDto(
                notificationId,
                recipientId,
                NotificationType.MATCH_RESULT,
                "Message",
                status,
                OffsetDateTime.now()
        );
    }
}
