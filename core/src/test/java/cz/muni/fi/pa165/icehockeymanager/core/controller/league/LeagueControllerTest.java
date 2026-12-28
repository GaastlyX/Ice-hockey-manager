package cz.muni.fi.pa165.icehockeymanager.core.controller.league;


import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.GlobalExceptionHandler;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.core.config.SecurityConfig;
import cz.muni.fi.pa165.icehockeymanager.core.controller.league.LeagueController;
import cz.muni.fi.pa165.icehockeymanager.core.dto.league.LeagueDetailResponse;
import cz.muni.fi.pa165.icehockeymanager.core.facade.league.LeagueFacade;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LeagueController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class LeagueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LeagueFacade leagueFacade;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private LeagueDetailResponse pendingResponse(Long id) {
        return new LeagueDetailResponse(id, "League", 100, 20, 30,
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(1), "PENDING");
    }

    private LeagueDetailResponse activeResponse(Long id) {
        return new LeagueDetailResponse(id, "League", 100, 20, 30,
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(1), "ACTIVE");
    }

    private LeagueDetailResponse finishedResponse(Long id) {
        return new LeagueDetailResponse(id, "League", 100, 20, 30,
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(1), "FINISHED");
    }

    @Test
    void createLeague_happyPath() throws Exception {
        when(leagueFacade.createLeague(any())).thenReturn(pendingResponse(1L));

        String json = """
            {
              "name": "League",
              "settings": {
                "salaryCap": 100,
                "minRosterSize": 20,
                "maxRosterSize": 30,
                "transferWindowStart": "%s",
                "transferWindowEnd": "%s"
              }
            }
            """.formatted(
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1)
        );

        mockMvc.perform(post("/api/leagues")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("League"))
                .andExpect(jsonPath("$.salaryCap").value(100))
                .andExpect(jsonPath("$.state").value("PENDING"));
    }

    @Test
    void createLeague_badPath() throws Exception {
        when(leagueFacade.createLeague(any()))
                .thenThrow(new BadRequestException("League exists"));

        String validJson = """
            {
              "name": "League",
              "settings": {
                "salaryCap": 100,
                "minRosterSize": 20,
                "maxRosterSize": 30,
                "transferWindowStart": "%s",
                "transferWindowEnd": "%s"
              }
            }
            """.formatted(
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1)
        );

        mockMvc.perform(post("/api/leagues")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }


    @Test
    void getLeague_happyPath() throws Exception {
        when(leagueFacade.getLeagueById(1L)).thenReturn(pendingResponse(1L));

        mockMvc.perform(get("/api/leagues/1")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("League"))
                .andExpect(jsonPath("$.salaryCap").value(100));
    }

    @Test
    void getLatestLeague_happyPath() throws Exception {
        when(leagueFacade.getLatestLeague()).thenReturn(activeResponse(2L));

        mockMvc.perform(get("/api/leagues/latest")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.state").value("ACTIVE"));
    }

    @Test
    void getLatestLeague_notFound() throws Exception {
        when(leagueFacade.getLatestLeague())
                .thenThrow(new NotFoundException("League not found"));

        mockMvc.perform(get("/api/leagues/latest")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void getLeague_notFound() throws Exception {
        when(leagueFacade.getLeagueById(1L))
                .thenThrow(new NotFoundException("League not found"));

        mockMvc.perform(get("/api/leagues/1")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void updateLeague_happyPath() throws Exception {
        when(leagueFacade.updateLeague(any(), any())).thenReturn(pendingResponse(1L));

        String json = """
            {
              "name": "Updated"
            }
            """;

        mockMvc.perform(patch("/api/leagues/1")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("PENDING"));
    }

    @Test
    void updateLeague_badPath() throws Exception {
        when(leagueFacade.updateLeague(any(), any()))
                .thenThrow(new BadRequestException("Invalid"));

        mockMvc.perform(patch("/api/leagues/1")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"X\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }

    @Test
    void startLeague_happyPath() throws Exception {
        when(leagueFacade.startLeague()).thenReturn(activeResponse(1L));

        mockMvc.perform(post("/api/leagues/start")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("ACTIVE"));
    }

    @Test
    void startLeague_badPath() throws Exception {
        when(leagueFacade.startLeague())
                .thenThrow(new BadRequestException("No league"));

        mockMvc.perform(post("/api/leagues/start")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }

    @Test
    void finishLeague_happyPath() throws Exception {
        when(leagueFacade.finishLeague()).thenReturn(finishedResponse(1L));

        mockMvc.perform(post("/api/leagues/finish")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("FINISHED"));
    }

    @Test
    void finishLeague_badPath_noActiveLeague() throws Exception {
        when(leagueFacade.finishLeague())
                .thenThrow(new BadRequestException("No active league"));

        mockMvc.perform(post("/api/leagues/finish")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }

    @Test
    void getStandings_happyPath() throws Exception {
        when(leagueFacade.getStandings(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/leagues/1/standings")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk());
    }

    @Test
    void getStandings_notFound() throws Exception {
        when(leagueFacade.getStandings(1L))
                .thenThrow(new NotFoundException("League not found"));

        mockMvc.perform(get("/api/leagues/1/standings")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }
}
