package cz.muni.fi.pa165.icehockeymanager.history.controller;

import cz.muni.fi.pa165.icehockeymanager.common.exception.GlobalExceptionHandler;
import cz.muni.fi.pa165.icehockeymanager.history.config.SecurityConfig;
import cz.muni.fi.pa165.icehockeymanager.history.dto.LeagueParticipationRecordDto;
import cz.muni.fi.pa165.icehockeymanager.history.facade.LeagueParticipationFacade;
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

@WebMvcTest(LeagueParticipationHistoryRestController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class LeagueParticipationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LeagueParticipationFacade facade;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void getTeamsByLeague_returnsParticipationList() throws Exception {
        Long leagueId = 1L;
        UUID teamId = UUID.randomUUID();
        List<LeagueParticipationRecordDto> records = List.of(participationDto(teamId, leagueId));

        when(facade.findByLeague(leagueId)).thenReturn(records);

        mockMvc.perform(get("/api/history/leagues/{leagueId}/teams", leagueId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].teamId").value(teamId.toString()))
                .andExpect(jsonPath("$[0].leagueId").value(leagueId));
    }

    @Test
    void getTeamsByLeague_whenEmpty_returnsEmptyList() throws Exception {
        Long leagueId = 99L;
        when(facade.findByLeague(leagueId)).thenReturn(List.of());

        mockMvc.perform(get("/api/history/leagues/{leagueId}/teams", leagueId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getLeaguesByTeam_returnsParticipationList() throws Exception {
        UUID teamId = UUID.randomUUID();
        Long leagueId = 2L;
        List<LeagueParticipationRecordDto> records = List.of(participationDto(teamId, leagueId));

        when(facade.findByTeam(teamId)).thenReturn(records);

        mockMvc.perform(get("/api/history/leagues/teams/{teamId}", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].teamId").value(teamId.toString()))
                .andExpect(jsonPath("$[0].leagueId").value(leagueId));
    }

    @Test
    void getLeaguesByTeam_whenEmpty_returnsEmptyList() throws Exception {
        UUID teamId = UUID.randomUUID();
        when(facade.findByTeam(teamId)).thenReturn(List.of());

        mockMvc.perform(get("/api/history/leagues/teams/{teamId}", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getTeamsByLeague_multipleTeams_returnsAll() throws Exception {
        Long leagueId = 3L;
        List<LeagueParticipationRecordDto> records = List.of(
                participationDto(UUID.randomUUID(), leagueId),
                participationDto(UUID.randomUUID(), leagueId)
        );

        when(facade.findByLeague(leagueId)).thenReturn(records);

        mockMvc.perform(get("/api/history/leagues/{leagueId}/teams", leagueId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getTeamsByLeague_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/history/leagues/{leagueId}/teams", 1L))
                .andExpect(status().isUnauthorized());
    }

    private LeagueParticipationRecordDto participationDto(UUID teamId, Long leagueId) {
        return new LeagueParticipationRecordDto(
                UUID.randomUUID(),
                teamId,
                leagueId,
                OffsetDateTime.now().minusDays(7),
                OffsetDateTime.now()
        );
    }
}
