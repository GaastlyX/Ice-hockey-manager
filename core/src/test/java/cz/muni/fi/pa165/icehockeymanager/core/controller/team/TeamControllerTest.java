package cz.muni.fi.pa165.icehockeymanager.core.controller.team;

import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.GlobalExceptionHandler;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.PlayerDto;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.TeamDto;
import cz.muni.fi.pa165.icehockeymanager.core.facade.team.TeamFacade;
import cz.muni.fi.pa165.icehockeymanager.core.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TeamController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class TeamControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TeamFacade teamFacade;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void getAllTeams_shouldReturnListOfTeams() throws Exception {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        when(teamFacade.getAllTeams()).thenReturn(List.of(
                new TeamDto(id1, "HC Sparta", null, null, 0L),
                new TeamDto(id2, "Frolunda HC", null, 1L, 500_000L)
        ));

        mockMvc.perform(get("/api/teams")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("HC Sparta"))
                .andExpect(jsonPath("$[1].name").value("Frolunda HC"))
                .andExpect(jsonPath("$[1].leagueId").value(1));
    }

    @Test
    void getAllTeams_shouldReturnEmptyList_whenNoTeamsExist() throws Exception {
        when(teamFacade.getAllTeams()).thenReturn(List.of());

        mockMvc.perform(get("/api/teams")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getAllTeams_shouldReturn401_whenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/teams"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createTeam_shouldReturnCreatedTeam() throws Exception {
        UUID id = UUID.randomUUID();

        when(teamFacade.createTeam(any())).thenReturn(new TeamDto(id, "Bruins", null, null, 0L));

        mockMvc.perform(post("/api/teams")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bruins",
                                  "initialBudget": 5000000
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Bruins"));
    }

    @Test
    void createTeam_shouldReturnBadRequest_whenNameIsBlank() throws Exception {
        mockMvc.perform(post("/api/teams")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "   "
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    void updateTeam_shouldReturnUpdatedTeam() throws Exception {
        UUID id = UUID.randomUUID();

        when(teamFacade.updateTeam(eq(id), any())).thenReturn(new TeamDto(id, "Updated Bruins", null, null, 10_000_000L));

        mockMvc.perform(put("/api/teams/{id}", id)
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Updated Bruins",
                                  "budget": 10000000
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Updated Bruins"))
                .andExpect(jsonPath("$.budget").value(10_000_000));
    }

    @Test
    void addPlayer_shouldReturnUpdatedTeam() throws Exception {
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        when(teamFacade.addPlayer(any())).thenReturn(new TeamDto(teamId, "Bruins", null, null, 0L));

        mockMvc.perform(post("/api/teams/players/add")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "teamId": "%s",
                                  "playerId": "%s"
                                }
                                """.formatted(teamId, playerId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(teamId.toString()));
    }

    @Test
    void addPlayer_shouldReturnBadRequest_whenPlayerAlreadyAssigned() throws Exception {
        when(teamFacade.addPlayer(any())).thenThrow(new BadRequestException("Player already assigned to another team"));

        mockMvc.perform(post("/api/teams/players/add")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "teamId": "%s",
                                  "playerId": "%s"
                                }
                                """.formatted(UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }

    @Test
    void removePlayer_shouldReturnUpdatedTeam() throws Exception {
        UUID teamId = UUID.randomUUID();

        when(teamFacade.removePlayer(any())).thenReturn(new TeamDto(teamId, "Bruins", null, null, 0L));

        mockMvc.perform(delete("/api/teams/players/remove")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "teamId": "%s",
                                  "playerId": "%s"
                                }
                                """.formatted(teamId, UUID.randomUUID())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(teamId.toString()));
    }

    @Test
    void getFreeAgents_shouldReturnList() throws Exception {
        when(teamFacade.getFreeAgents()).thenReturn(List.of(playerDto("Free Agent")));

        mockMvc.perform(get("/api/teams/free-agents")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Free Agent"));
    }

    @Test
    void getPlayersByTeam_shouldReturnTeamPlayers() throws Exception {
        UUID teamId = UUID.randomUUID();
        when(teamFacade.getPlayersByTeam(teamId)).thenReturn(List.of(playerDto("Team Player")));

        mockMvc.perform(get("/api/teams/{teamId}/players", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Team Player"));
    }

    @Test
    void getPlayersByTeam_shouldReturnNotFound_whenTeamDoesNotExist() throws Exception {
        UUID teamId = UUID.randomUUID();
        when(teamFacade.getPlayersByTeam(teamId)).thenThrow(new NotFoundException("Team not found"));

        mockMvc.perform(get("/api/teams/{teamId}/players", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Team not found"));
    }

    @Test
    void registerAsManager_shouldUseJwtUserIdAndReturnUpdatedTeam() throws Exception {
        UUID teamId = UUID.randomUUID();
        UUID managerId = UUID.randomUUID();

        when(teamFacade.assignManager(eq(teamId), eq(managerId)))
                .thenReturn(new TeamDto(teamId, "Bruins", managerId, null, 0L));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/teams/manager")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER").claim("userId", managerId.toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_MANAGER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "teamId": "%s" }
                                """.formatted(teamId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(teamId.toString()))
                .andExpect(jsonPath("$.managerId").value(managerId.toString()));
    }

    @Test
    void registerAsManager_shouldReturn403_whenCalledByAdmin() throws Exception {
        UUID teamId = UUID.randomUUID();

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/teams/manager")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN").claim("userId", UUID.randomUUID().toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "teamId": "%s" }
                                """.formatted(teamId)))
                .andExpect(status().isForbidden());
    }

    @Test
    void getMyTeam_shouldReturnTeam_whenManagerHasTeam() throws Exception {
        UUID managerId = UUID.randomUUID();
        UUID teamId = UUID.randomUUID();

        when(teamFacade.getTeamByManager(managerId))
                .thenReturn(Optional.of(new TeamDto(teamId, "My Team", managerId, null, 0L)));

        mockMvc.perform(get("/api/teams/my-team")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER").claim("userId", managerId.toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(teamId.toString()))
                .andExpect(jsonPath("$.managerId").value(managerId.toString()));
    }

    @Test
    void getMyTeam_shouldReturnEmpty_whenManagerHasNoTeam() throws Exception {
        UUID managerId = UUID.randomUUID();

        when(teamFacade.getTeamByManager(managerId)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/teams/my-team")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER").claim("userId", managerId.toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk());
    }

    @Test
    void getTeamByManager_shouldReturn403_whenCalledByManager() throws Exception {
        mockMvc.perform(get("/api/teams/manager/{managerId}", UUID.randomUUID())
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void getTeamByManager_shouldReturn200_whenCalledByAdmin() throws Exception {
        UUID managerId = UUID.randomUUID();
        UUID teamId = UUID.randomUUID();

        when(teamFacade.getTeamByManager(managerId))
                .thenReturn(Optional.of(new TeamDto(teamId, "Some Team", managerId, null, 0L)));

        mockMvc.perform(get("/api/teams/manager/{managerId}", managerId)
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(teamId.toString()));
    }

    private PlayerDto playerDto(String name) {
        return new PlayerDto(
                UUID.randomUUID(),
                name,
                "Czech",
                Position.FORWARD,
                25,
                80,
                80,
                80,
                80,
                80,
                0,
                80.0
        );
    }
}
