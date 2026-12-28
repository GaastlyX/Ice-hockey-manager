package cz.muni.fi.pa165.icehockeymanager.history.controller;

import cz.muni.fi.pa165.icehockeymanager.common.exception.GlobalExceptionHandler;
import cz.muni.fi.pa165.icehockeymanager.history.config.SecurityConfig;
import cz.muni.fi.pa165.icehockeymanager.history.dto.PlayerMatchRecordDto;
import cz.muni.fi.pa165.icehockeymanager.history.facade.PlayerMatchHistoryFacade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PlayerMatchHistoryRestController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class PlayerMatchHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlayerMatchHistoryFacade facade;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void getByPlayer_returnsPlayerMatchRecords() throws Exception {
        UUID playerId = UUID.randomUUID();
        List<PlayerMatchRecordDto> records = List.of(dto(playerId, UUID.randomUUID(), UUID.randomUUID(), 2, 1));
        when(facade.findByPlayerId(playerId)).thenReturn(records);

        mockMvc.perform(get("/api/history/players/{playerId}/matches", playerId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].playerId").value(playerId.toString()))
                .andExpect(jsonPath("$[0].goals").value(2))
                .andExpect(jsonPath("$[0].assists").value(1));
    }

    @Test
    void getByPlayer_whenEmpty_returnsEmptyList() throws Exception {
        UUID playerId = UUID.randomUUID();
        when(facade.findByPlayerId(playerId)).thenReturn(List.of());

        mockMvc.perform(get("/api/history/players/{playerId}/matches", playerId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getByMatch_returnsAllPlayerStatsForMatch() throws Exception {
        UUID matchId = UUID.randomUUID();
        UUID p1 = UUID.randomUUID();
        UUID p2 = UUID.randomUUID();
        List<PlayerMatchRecordDto> records = List.of(
                dto(p1, UUID.randomUUID(), matchId, 1, 0),
                dto(p2, UUID.randomUUID(), matchId, 0, 2)
        );
        when(facade.findByMatchId(matchId)).thenReturn(records);

        mockMvc.perform(get("/api/history/matches/{matchId}/players", matchId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].matchId").value(matchId.toString()))
                .andExpect(jsonPath("$[1].matchId").value(matchId.toString()));
    }

    @Test
    void getByMatch_whenEmpty_returnsEmptyList() throws Exception {
        UUID matchId = UUID.randomUUID();
        when(facade.findByMatchId(matchId)).thenReturn(List.of());

        mockMvc.perform(get("/api/history/matches/{matchId}/players", matchId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    private PlayerMatchRecordDto dto(UUID playerId, UUID teamId, UUID matchId, int goals, int assists) {
        return new PlayerMatchRecordDto(UUID.randomUUID(), playerId, teamId, matchId, goals, assists, OffsetDateTime.now().minusDays(1));
    }
}
