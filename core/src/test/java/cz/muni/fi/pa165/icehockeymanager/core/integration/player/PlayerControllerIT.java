package cz.muni.fi.pa165.icehockeymanager.core.integration.player;

import tools.jackson.databind.ObjectMapper;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.CreatePlayerRequest;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.UpdatePlayerRequest;
import cz.muni.fi.pa165.icehockeymanager.core.repository.player.PlayerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "springdoc.api-docs.enabled=false",
        "springdoc.swagger-ui.enabled=false",
        "springdoc.enable-default-api-docs=false"
})
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
class PlayerControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createPlayer_shouldPersistPlayerAndReturnResponse() throws Exception {
        mockMvc.perform(post("/api/players")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreatePlayerRequest("Jaromir Jagr", "Czech", Position.FORWARD, 25, 90, 85, 80, 60, 88, 500000))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Jaromir Jagr"))
                .andExpect(jsonPath("$.position").value("FORWARD"));

        assertThat(playerRepository.findAll()).hasSize(1);
    }

    @Test
    void getPlayerById_shouldReturnPlayer() throws Exception {
        Player player = playerRepository.save(player("Jaromir Jagr", Position.FORWARD));

        mockMvc.perform(get("/api/players/{id}", player.getId())
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(player.getId().toString()))
                .andExpect(jsonPath("$.name").value("Jaromir Jagr"));
    }

    @Test
    void getAllPlayers_shouldReturnAllPlayers() throws Exception {
        playerRepository.save(player("P1", Position.FORWARD));
        playerRepository.save(player("P2", Position.DEFENDER));

        mockMvc.perform(get("/api/players")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void updatePlayer_shouldUpdatePlayerAndReturnResponse() throws Exception {
        Player player = playerRepository.save(player("Jaromir Jagr", Position.FORWARD));

        mockMvc.perform(put("/api/players/{id}", player.getId())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdatePlayerRequest(95, null, null, null, null, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shootingAccuracy").value(95))
                .andExpect(jsonPath("$.speed").value(85));

        Player updated = playerRepository.findById(player.getId()).orElseThrow();
        assertThat(updated.getShootingAccuracy()).isEqualTo(95);
    }

    @Test
    void deletePlayer_shouldDeletePlayerAndReturnNoContent() throws Exception {
        Player player = playerRepository.save(player("Jaromir Jagr", Position.FORWARD));

        mockMvc.perform(delete("/api/players/{id}", player.getId())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNoContent());

        assertThat(playerRepository.findById(player.getId())).isEmpty();
    }

    @Test
    void getOverallRating_shouldReturnCalculatedRating() throws Exception {
        Player player = playerRepository.save(player("Jaromir Jagr", Position.FORWARD));

        mockMvc.perform(get("/api/players/{id}/rating", player.getId())
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(content().string("83.55"));
    }

    @Test
    void getTopPlayersByPosition_shouldReturnFilteredList() throws Exception {
        playerRepository.save(player("Top Forward", Position.FORWARD));
        playerRepository.save(player("Top Defender", Position.DEFENDER));

        mockMvc.perform(get("/api/players/top")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER")))
                        .param("position", "FORWARD")
                        .param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].position").value("FORWARD"));
    }

    @Test
    void updatePlayer_shouldReturnNotFound_whenPlayerDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(put("/api/players/{id}", id)
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdatePlayerRequest(95, null, null, null, null, null))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    private Player player(String name, Position position) {
        return Player.builder()
                .name(name)
                .nationality("Czech")
                .position(position)
                .age(25)
                .shootingAccuracy(position == Position.FORWARD ? 90 : 70)
                .speed(85)
                .endurance(80)
                .defensiveAbility(position == Position.DEFENDER ? 90 : 60)
                .currentForm(88)
                .build();
    }
}
