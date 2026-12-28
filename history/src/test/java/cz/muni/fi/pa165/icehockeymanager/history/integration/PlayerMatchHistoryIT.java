package cz.muni.fi.pa165.icehockeymanager.history.integration;

import cz.muni.fi.pa165.icehockeymanager.history.domain.PlayerMatchRecord;
import cz.muni.fi.pa165.icehockeymanager.history.repository.PlayerMatchHistoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "springdoc.api-docs.enabled=false",
        "springdoc.swagger-ui.enabled=false",
        "springdoc.enable-default-api-docs=false"
})
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
class PlayerMatchHistoryIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private PlayerMatchHistoryRepository repository;

    @Test
    void getByPlayer_returnsSavedRecordsSortedNewestFirst() throws Exception {
        UUID playerId = UUID.randomUUID();
        UUID matchId1 = UUID.randomUUID();
        UUID matchId2 = UUID.randomUUID();

        repository.save(record(playerId, UUID.randomUUID(), matchId1, 0, 1, OffsetDateTime.now().minusDays(5)));
        repository.save(record(playerId, UUID.randomUUID(), matchId2, 2, 0, OffsetDateTime.now().minusDays(1)));

        mockMvc.perform(get("/api/history/players/{playerId}/matches", playerId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].goals").value(2))
                .andExpect(jsonPath("$[1].goals").value(0));
    }

    @Test
    void getByPlayer_excludesOtherPlayersRecords() throws Exception {
        UUID playerA = UUID.randomUUID();
        UUID playerB = UUID.randomUUID();

        repository.save(record(playerA, UUID.randomUUID(), UUID.randomUUID(), 1, 0, OffsetDateTime.now().minusDays(1)));
        repository.save(record(playerB, UUID.randomUUID(), UUID.randomUUID(), 2, 1, OffsetDateTime.now().minusDays(1)));

        mockMvc.perform(get("/api/history/players/{playerId}/matches", playerA)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].playerId").value(playerA.toString()));
    }

    @Test
    void getByPlayer_whenNoRecords_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/history/players/{playerId}/matches", UUID.randomUUID())
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getByMatch_returnsAllPlayersForThatMatch() throws Exception {
        UUID matchId = UUID.randomUUID();
        UUID otherMatchId = UUID.randomUUID();

        repository.save(record(UUID.randomUUID(), UUID.randomUUID(), matchId,      1, 1, OffsetDateTime.now().minusDays(1)));
        repository.save(record(UUID.randomUUID(), UUID.randomUUID(), matchId,      0, 2, OffsetDateTime.now().minusDays(1)));
        repository.save(record(UUID.randomUUID(), UUID.randomUUID(), otherMatchId, 1, 0, OffsetDateTime.now().minusDays(2)));

        mockMvc.perform(get("/api/history/matches/{matchId}/players", matchId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].matchId").value(matchId.toString()))
                .andExpect(jsonPath("$[1].matchId").value(matchId.toString()));
    }

    @Test
    void getByMatch_whenNoRecords_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/history/matches/{matchId}/players", UUID.randomUUID())
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    private PlayerMatchRecord record(UUID playerId, UUID teamId, UUID matchId,
                                     int goals, int assists, OffsetDateTime playedAt) {
        return PlayerMatchRecord.builder()
                .playerId(playerId)
                .teamId(teamId)
                .matchId(matchId)
                .goals(goals)
                .assists(assists)
                .playedAt(playedAt)
                .build();
    }
}
