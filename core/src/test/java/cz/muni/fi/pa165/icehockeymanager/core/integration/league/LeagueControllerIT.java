package cz.muni.fi.pa165.icehockeymanager.core.integration.league;


import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.LeagueSettings;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.LeagueState;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.messaging.CoreEventPublisher;
import cz.muni.fi.pa165.icehockeymanager.core.repository.league.LeagueRepository;
import cz.muni.fi.pa165.icehockeymanager.core.repository.team.TeamRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest(properties = {
        "springdoc.api-docs.enabled=false",
        "springdoc.swagger-ui.enabled=false",
        "springdoc.enable-default-api-docs=false"
})
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
class LeagueControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private CoreEventPublisher coreEventPublisher;

    @Autowired
    private LeagueRepository leagueRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private LeagueSettings createSettings() {
        return new LeagueSettings(
                100,
                20,
                30,
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1)
        );
    }

    private String createLeagueJson(String name) {
        return """
            {
              "name": "%s",
              "settings": {
                "salaryCap": 100,
                "minRosterSize": 20,
                "maxRosterSize": 30,
                "transferWindowStart": "%s",
                "transferWindowEnd": "%s"
              }
            }
            """.formatted(
                name,
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1)
        );
    }


    @Test
    void createLeague_happyPath() throws Exception {
        mockMvc.perform(post("/api/leagues")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createLeagueJson("NHL")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("NHL"));

        assertThat(leagueRepository.findAll()).hasSize(1);
    }

    @Test
    void createLeague_badPath_alreadyExists() throws Exception {
        leagueRepository.save(
                League.builder()
                        .name("Existing")
                        .settings(createSettings())
                        .leagueState(LeagueState.PENDING)
                        .build()
        );

        mockMvc.perform(post("/api/leagues")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createLeagueJson("New League")))
                .andExpect(status().isBadRequest());
    }


    @Test
    void getLeague_happyPath() throws Exception {
        League league = leagueRepository.save(
                League.builder()
                        .name("Test League")
                        .settings(createSettings())
                        .build()
        );

        mockMvc.perform(get("/api/leagues/{id}", league.getId())
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test League"));
    }

    @Test
    void getLatestLeague_shouldPreferActiveLeague() throws Exception {
        leagueRepository.save(
                League.builder()
                        .name("Finished League")
                        .settings(createSettings())
                        .leagueState(LeagueState.FINISHED)
                        .build()
        );
        leagueRepository.save(
                League.builder()
                        .name("Active League")
                        .settings(createSettings())
                        .leagueState(LeagueState.ACTIVE)
                        .build()
        );

        mockMvc.perform(get("/api/leagues/latest")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Active League"))
                .andExpect(jsonPath("$.state").value("ACTIVE"));
    }

    @Test
    void getLatestLeague_shouldFallbackToHighestIdLeague() throws Exception {
        leagueRepository.save(
                League.builder()
                        .name("Older League")
                        .settings(createSettings())
                        .leagueState(LeagueState.FINISHED)
                        .build()
        );
        League latestLeague = leagueRepository.save(
                League.builder()
                        .name("Latest League")
                        .settings(createSettings())
                        .leagueState(LeagueState.FINISHED)
                        .build()
        );

        mockMvc.perform(get("/api/leagues/latest")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(latestLeague.getId()))
                .andExpect(jsonPath("$.name").value("Latest League"))
                .andExpect(jsonPath("$.state").value("FINISHED"));
    }

    @Test
    void getLatestLeague_notFound() throws Exception {
        mockMvc.perform(get("/api/leagues/latest")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void getLeague_notFound() throws Exception {
        mockMvc.perform(get("/api/leagues/{id}", 999L)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isNotFound());
    }


    @Test
    void updateLeague_happyPath() throws Exception {
        League league = leagueRepository.save(
                League.builder()
                        .name("Old Name")
                        .settings(createSettings())
                        .leagueState(LeagueState.PENDING)
                        .build()
        );

        String body = """
            {
              "name": "Updated League"
            }
            """;

        mockMvc.perform(patch("/api/leagues/{id}", league.getId())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated League"));
    }

    @Test
    void updateLeague_badPath_wrongState() throws Exception {
        League league = leagueRepository.save(
                League.builder()
                        .name("League")
                        .settings(createSettings())
                        .leagueState(LeagueState.ACTIVE)
                        .build()
        );

        String body = """
            {
              "name": "Updated"
            }
            """;

        mockMvc.perform(patch("/api/leagues/{id}", league.getId())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }


    @Test
    void startLeague_happyPath() throws Exception {
        LeagueSettings relaxedSettings = new LeagueSettings(
                100, 0, 30,
                LocalDate.now().minusDays(1),
                LocalDate.now().plusDays(1)
        );
        League league = leagueRepository.saveAndFlush(
                League.builder()
                        .name("League")
                        .settings(relaxedSettings)
                        .leagueState(LeagueState.PENDING)
                        .build()
        );

        teamRepository.save(Team.builder().name("Team A").league(league).build());
        teamRepository.save(Team.builder().name("Team B").league(league).build());

        mockMvc.perform(post("/api/leagues/start")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("ACTIVE"));
    }

    @Test
    void startLeague_badPath_notEnoughTeams() throws Exception {
        League league = leagueRepository.saveAndFlush(
                League.builder()
                        .name("League")
                        .settings(createSettings())
                        .leagueState(LeagueState.PENDING)
                        .build()
        );

        teamRepository.save(Team.builder().name("Only Team").league(league).build());

        mockMvc.perform(post("/api/leagues/start")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isBadRequest());
    }


    @Test
    void getStandings_happyPath() throws Exception {
        League league = leagueRepository.save(
                League.builder()
                        .name("League")
                        .settings(createSettings())
                        .build()
        );

        mockMvc.perform(get("/api/leagues/{id}/standings", league.getId())
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk());
    }

    @Test
    void getStandings_notFound() throws Exception {
        mockMvc.perform(get("/api/leagues/{id}/standings", 999L)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void finishLeague_badPath_noActiveLeague() throws Exception {
        mockMvc.perform(post("/api/leagues/finish")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void enrollTeam_happyPath() throws Exception {
        League league = leagueRepository.saveAndFlush(
                League.builder()
                        .name("League")
                        .settings(createSettings())
                        .leagueState(LeagueState.PENDING)
                        .build()
        );
        Team team = teamRepository.saveAndFlush(Team.builder().name("Team A").build());

        mockMvc.perform(post("/api/leagues/{leagueId}/teams/{teamId}", league.getId(), team.getId())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.leagueId").value(league.getId()));

        Team updated = teamRepository.findById(team.getId()).orElseThrow();
        assertThat(updated.getLeague().getId()).isEqualTo(league.getId());
    }
}
