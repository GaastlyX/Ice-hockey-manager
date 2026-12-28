package cz.muni.fi.pa165.icehockeymanager.notification.integration;

import cz.muni.fi.pa165.icehockeymanager.notification.repository.NotificationRepository;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.Notification;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationStatus;
import cz.muni.fi.pa165.icehockeymanager.notification.domain.NotificationType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "springdoc.api-docs.enabled=false",
        "springdoc.swagger-ui.enabled=false",
        "springdoc.enable-default-api-docs=false",
        "spring.jms.listener.auto-startup=false"
})
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
class NotificationRestControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    void getNotificationsByRecipient_returnsFilteredNotificationsSortedNewestFirst() throws Exception {
        UUID recipientId = UUID.randomUUID();
        Notification olderUnread = notificationRepository.save(notification(
                recipientId,
                NotificationStatus.UNREAD,
                "Older unread",
                OffsetDateTime.now().minusDays(3)
        ));
        Notification newerUnread = notificationRepository.save(notification(
                recipientId,
                NotificationStatus.UNREAD,
                "Newer unread",
                OffsetDateTime.now().minusHours(2)
        ));
        notificationRepository.save(notification(
                recipientId,
                NotificationStatus.READ,
                "Read message",
                OffsetDateTime.now().minusHours(1)
        ));
        notificationRepository.save(notification(
                UUID.randomUUID(),
                NotificationStatus.UNREAD,
                "Different recipient",
                OffsetDateTime.now()
        ));

        mockMvc.perform(get("/api/notifications")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER").claim("userId", recipientId.toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_MANAGER")))
                        .param("status", "UNREAD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(newerUnread.getId().toString()))
                .andExpect(jsonPath("$[0].status").value("UNREAD"))
                .andExpect(jsonPath("$[1].id").value(olderUnread.getId().toString()));
    }

    @Test
    void markAsRead_updatesPersistedNotification() throws Exception {
        UUID recipientId = UUID.randomUUID();
        Notification notification = notificationRepository.save(notification(
                recipientId,
                NotificationStatus.UNREAD,
                "Needs read update",
                OffsetDateTime.now().minusMinutes(10)
        ));

        mockMvc.perform(patch("/api/notifications/{id}/read", notification.getId())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN").claim("userId", recipientId.toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(notification.getId().toString()))
                .andExpect(jsonPath("$.status").value("READ"));

        Notification updated = notificationRepository.findById(notification.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(NotificationStatus.READ);
    }

    @Test
    void markAsRead_whenNotificationMissing_returns404() throws Exception {
        mockMvc.perform(patch("/api/notifications/{id}/read", UUID.randomUUID())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN").claim("userId", UUID.randomUUID().toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Notification not found"));
    }

    private Notification notification(
            UUID recipientId,
            NotificationStatus status,
            String message,
            OffsetDateTime createdAt
    ) {
        return Notification.builder()
                .recipientId(recipientId)
                .type(NotificationType.MATCH_RESULT)
                .message(message)
                .status(status)
                .createdAt(createdAt)
                .build();
    }
}
