package cz.muni.fi.pa165.icehockeymanager.core.controller.player;

import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.GlobalExceptionHandler;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.core.config.SecurityConfig;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.PlayerDto;
import cz.muni.fi.pa165.icehockeymanager.core.facade.player.PlayerFacade;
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
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PlayerController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class PlayerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlayerFacade playerFacade;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void createPlayer_shouldReturnCreatedPlayer() throws Exception {
        UUID id = UUID.randomUUID();

        when(playerFacade.createPlayer(any())).thenReturn(playerDto(id, "Jaromir Jagr", Position.FORWARD, 83.8));

        mockMvc.perform(post("/api/players")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Jaromir Jagr",
                                  "nationality": "Czech",
                                  "position": "FORWARD",
                                  "age": 25,
                                  "shootingAccuracy": 90,
                                  "speed": 85,
                                  "endurance": 80,
                                  "defensiveAbility": 60,
                                  "currentForm": 88,
                                  "salary": 500000
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Jaromir Jagr"))
                .andExpect(jsonPath("$.position").value("FORWARD"));
    }

    @Test
    void createPlayer_shouldReturnBadRequest_whenValidationFails() throws Exception {
        mockMvc.perform(post("/api/players")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "   ",
                                  "nationality": "Czech",
                                  "position": "FORWARD",
                                  "age": 10,
                                  "shootingAccuracy": 90,
                                  "speed": 85,
                                  "endurance": 80,
                                  "defensiveAbility": 60,
                                  "currentForm": 88,
                                  "salary": 500000
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.path").value("/api/players"));
    }

    @Test
    void updatePlayer_shouldReturnUpdatedPlayer() throws Exception {
        UUID id = UUID.randomUUID();

        when(playerFacade.updatePlayerAttributes(eq(id), any()))
                .thenReturn(playerDto(id, "Jaromir Jagr", Position.FORWARD, 84.6));

        mockMvc.perform(put("/api/players/{id}", id)
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shootingAccuracy": 95
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.overallRating").value(84.6));
    }

    @Test
    void updatePlayer_shouldReturnNotFound_whenPlayerDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();

        when(playerFacade.updatePlayerAttributes(eq(id), any()))
                .thenThrow(new NotFoundException("Player not found"));

        mockMvc.perform(put("/api/players/{id}", id)
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "shootingAccuracy": 95
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Player not found"));
    }

    @Test
    void deletePlayer_shouldReturnNoContent() throws Exception {
        UUID id = UUID.randomUUID();

        doNothing().when(playerFacade).deletePlayer(id);

        mockMvc.perform(delete("/api/players/{id}", id)
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNoContent());
    }

    @Test
    void deletePlayer_shouldReturnNotFound_whenPlayerDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();

        doThrow(new NotFoundException("Player not found"))
                .when(playerFacade).deletePlayer(id);

        mockMvc.perform(delete("/api/players/{id}", id)
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Player not found"));
    }

    @Test
    void getPlayerById_shouldReturnPlayer() throws Exception {
        UUID id = UUID.randomUUID();

        when(playerFacade.getPlayerById(id)).thenReturn(playerDto(id, "Jaromir Jagr", Position.FORWARD, 83.8));

        mockMvc.perform(get("/api/players/{id}", id)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Jaromir Jagr"));
    }

    @Test
    void getAllPlayers_shouldReturnList() throws Exception {
        when(playerFacade.getAllPlayers()).thenReturn(List.of(
                playerDto(UUID.randomUUID(), "P1", Position.FORWARD, 80.0),
                playerDto(UUID.randomUUID(), "P2", Position.DEFENDER, 70.0)
        ));

        mockMvc.perform(get("/api/players")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getOverallRating_shouldReturnRating() throws Exception {
        UUID id = UUID.randomUUID();

        when(playerFacade.calculateOverallRating(id)).thenReturn(83.8);

        mockMvc.perform(get("/api/players/{id}/rating", id)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(content().string("83.8"));
    }

    @Test
    void getTopPlayersByPosition_shouldReturnFilteredList() throws Exception {
        when(playerFacade.getTopPlayersByPosition(Position.FORWARD, 5))
                .thenReturn(List.of(playerDto(UUID.randomUUID(), "Jagr", Position.FORWARD, 83.8)));

        mockMvc.perform(get("/api/players/top")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER")))
                        .param("position", "FORWARD")
                        .param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].position").value("FORWARD"));
    }

    @Test
    void createPlayer_shouldReturnBadRequest_whenBusinessRuleFails() throws Exception {
        when(playerFacade.createPlayer(any())).thenThrow(new BadRequestException("Invalid player data"));

        mockMvc.perform(post("/api/players")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Jagr",
                                  "nationality": "Czech",
                                  "position": "FORWARD",
                                  "age": 25,
                                  "shootingAccuracy": 90,
                                  "speed": 85,
                                  "endurance": 80,
                                  "defensiveAbility": 60,
                                  "currentForm": 88,
                                  "salary": 500000
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Invalid player data"));
    }

    private PlayerDto playerDto(UUID id, String name, Position position, double overallRating) {
        return new PlayerDto(
                id,
                name,
                "Czech",
                position,
                25,
                90,
                85,
                80,
                60,
                88,
                0,
                overallRating
        );
    }
}
