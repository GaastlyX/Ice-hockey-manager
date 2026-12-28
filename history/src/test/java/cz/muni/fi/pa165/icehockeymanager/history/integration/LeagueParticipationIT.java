package cz.muni.fi.pa165.icehockeymanager.history.integration;

import cz.muni.fi.pa165.icehockeymanager.history.domain.LeagueParticipationRecord;
import cz.muni.fi.pa165.icehockeymanager.history.repository.LeagueParticipationRepository;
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
class LeagueParticipationIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private LeagueParticipationRepository repository;

    @Test
    void getTeamsByLeague_returnsSavedRecords() throws Exception {
        Long leagueId = 10L;
        UUID teamA = UUID.randomUUID();
        UUID teamB = UUID.randomUUID();

        repository.save(participationRecord(teamA, leagueId));
        repository.save(participationRecord(teamB, leagueId));

        mockMvc.perform(get("/api/history/leagues/{leagueId}/teams", leagueId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getTeamsByLeague_filtersOtherLeagues() throws Exception {
        Long leagueA = 10L;
        Long leagueB = 20L;
        UUID teamId = UUID.randomUUID();

        repository.save(participationRecord(teamId, leagueA));
        repository.save(participationRecord(UUID.randomUUID(), leagueB));

        mockMvc.perform(get("/api/history/leagues/{leagueId}/teams", leagueA)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].teamId").value(teamId.toString()))
                .andExpect(jsonPath("$[0].leagueId").value(leagueA));
    }

    @Test
    void getTeamsByLeague_whenNoRecords_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/history/leagues/{leagueId}/teams", 999L)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getLeaguesByTeam_returnsSavedRecords() throws Exception {
        UUID teamId = UUID.randomUUID();

        repository.save(participationRecord(teamId, 10L));
        repository.save(participationRecord(teamId, 20L));

        mockMvc.perform(get("/api/history/leagues/teams/{teamId}", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getLeaguesByTeam_filtersOtherTeams() throws Exception {
        UUID teamA = UUID.randomUUID();
        UUID teamB = UUID.randomUUID();
        Long leagueId = 10L;

        repository.save(participationRecord(teamA, leagueId));
        repository.save(participationRecord(teamB, leagueId));

        mockMvc.perform(get("/api/history/leagues/teams/{teamId}", teamA)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].teamId").value(teamA.toString()));
    }

    @Test
    void getLeaguesByTeam_whenNoRecords_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/history/leagues/teams/{teamId}", UUID.randomUUID())
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getTeamsByLeague_responseContainsExpectedFields() throws Exception {
        Long leagueId = 5L;
        UUID teamId = UUID.randomUUID();
        OffsetDateTime finishedAt = OffsetDateTime.now().minusDays(3);

        repository.save(LeagueParticipationRecord.builder()
                .teamId(teamId)
                .leagueId(leagueId)
                .finishedAt(finishedAt)
                .build());

        mockMvc.perform(get("/api/history/leagues/{leagueId}/teams", leagueId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].teamId").value(teamId.toString()))
                .andExpect(jsonPath("$[0].leagueId").value(leagueId))
                .andExpect(jsonPath("$[0].finishedAt").exists())
                .andExpect(jsonPath("$[0].recordedAt").exists());
    }

    private LeagueParticipationRecord participationRecord(UUID teamId, Long leagueId) {
        return LeagueParticipationRecord.builder()
                .teamId(teamId)
                .leagueId(leagueId)
                .finishedAt(OffsetDateTime.now().minusDays(7))
                .build();
    }
}
