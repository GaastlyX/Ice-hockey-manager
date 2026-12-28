package cz.muni.fi.pa165.icehockeymanager.core.integration.team;

import tools.jackson.databind.ObjectMapper;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.AddPlayerRequest;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.CreateTeamRequest;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.RemovePlayerRequest;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.UpdateTeamRequest;
import cz.muni.fi.pa165.icehockeymanager.core.repository.player.PlayerRepository;
import cz.muni.fi.pa165.icehockeymanager.core.repository.team.TeamRepository;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class TeamControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllTeams_shouldReturnAllPersistedTeams() throws Exception {
        teamRepository.save(Team.builder().name("HC Sparta Praha").build());
        teamRepository.save(Team.builder().name("Frolunda HC").build());

        mockMvc.perform(get("/api/teams")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].name").value(containsInAnyOrder("HC Sparta Praha", "Frolunda HC")));
    }

    @Test
    void getAllTeams_shouldReturnEmptyList_whenNoTeamsSaved() throws Exception {
        mockMvc.perform(get("/api/teams")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void createTeam_shouldPersistTeamAndReturnResponse() throws Exception {
        mockMvc.perform(post("/api/teams")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateTeamRequest("Brno Kometa", 3_000_000))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Brno Kometa"));

        assertThat(teamRepository.findAll()).hasSize(1);
    }

    @Test
    void updateTeam_shouldUpdateTeamAndReturnResponse() throws Exception {
        Team team = teamRepository.save(Team.builder().name("Old Team").build());

        mockMvc.perform(put("/api/teams/{id}", team.getId())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateTeamRequest("Updated Team", null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Team"));

        assertThat(teamRepository.findById(team.getId()).orElseThrow().getName()).isEqualTo("Updated Team");
    }

    @Test
    void registerAsManager_shouldAssignAuthenticatedUserToTeam() throws Exception {
        UUID managerId = UUID.randomUUID();
        Team team = teamRepository.save(Team.builder().name("Test Team").build());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/teams/manager")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER").claim("userId", managerId.toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_MANAGER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "teamId": "%s" }
                                """.formatted(team.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.managerId").value(managerId.toString()));

        assertThat(teamRepository.findById(team.getId()).orElseThrow().getManagerId()).isEqualTo(managerId);
    }

    @Test
    void registerAsManager_shouldReturn403_whenCalledByAdmin() throws Exception {
        Team team = teamRepository.save(Team.builder().name("Test Team").build());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/teams/manager")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN").claim("userId", UUID.randomUUID().toString()))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "teamId": "%s" }
                                """.formatted(team.getId())))
                .andExpect(status().isForbidden());
    }

    @Test
    void addPlayer_shouldAssignPlayerToTeam() throws Exception {
        Team team = teamRepository.save(Team.builder().name("Test Team").build());
        Player player = playerRepository.save(player("Player A"));

        mockMvc.perform(post("/api/teams/players/add")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AddPlayerRequest(team.getId(), player.getId()))))
                .andExpect(status().isOk());

        Player updated = playerRepository.findById(player.getId()).orElseThrow();
        assertThat(updated.getTeam().getId()).isEqualTo(team.getId());
    }

    @Test
    void removePlayer_shouldReleasePlayerFromTeam() throws Exception {
        Team team = teamRepository.save(Team.builder().name("Team A").build());
        Player player = playerRepository.save(player("Player A"));
        player.setTeam(team);
        playerRepository.save(player);

        mockMvc.perform(delete("/api/teams/players/remove")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RemovePlayerRequest(team.getId(), player.getId()))))
                .andExpect(status().isOk());

        Player updated = playerRepository.findById(player.getId()).orElseThrow();
        assertThat(updated.getTeam()).isNull();
    }

    @Test
    void getPlayersByTeam_shouldReturnPlayers() throws Exception {
        Team team = teamRepository.save(Team.builder().name("Team A").build());
        Player player = playerRepository.save(player("Team Player"));
        player.setTeam(team);
        playerRepository.save(player);

        mockMvc.perform(get("/api/teams/{teamId}/players", team.getId())
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Team Player"));
    }

    @Test
    void getFreeAgents_shouldReturnOnlyUnassignedPlayers() throws Exception {
        Team team = teamRepository.save(Team.builder().name("Assigned Team").build());
        Player assigned = playerRepository.save(player("Assigned Player"));
        assigned.setTeam(team);
        playerRepository.save(assigned);

        playerRepository.save(player("Free Agent"));

        mockMvc.perform(get("/api/teams/free-agents")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Free Agent"));
    }

    private Player player(String name) {
        return Player.builder()
                .name(name)
                .nationality("Czech")
                .position(Position.FORWARD)
                .age(25)
                .shootingAccuracy(80)
                .speed(80)
                .endurance(80)
                .defensiveAbility(80)
                .currentForm(80)
                .build();
    }
}
