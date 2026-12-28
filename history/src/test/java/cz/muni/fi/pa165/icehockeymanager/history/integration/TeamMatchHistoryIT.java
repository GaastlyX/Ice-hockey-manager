package cz.muni.fi.pa165.icehockeymanager.history.integration;

import cz.muni.fi.pa165.icehockeymanager.history.repository.TeamMatchHistoryRepository;
import cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult;
import cz.muni.fi.pa165.icehockeymanager.history.domain.TeamMatchRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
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
class TeamMatchHistoryIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private TeamMatchHistoryRepository repository;

    @Test
    void getTeamHistory_returnsSavedRecordsSortedNewestFirst() throws Exception {
        UUID teamId = UUID.randomUUID();
        UUID opponentId = UUID.randomUUID();
        OffsetDateTime older = OffsetDateTime.now().minusDays(5);
        OffsetDateTime newer = OffsetDateTime.now().minusDays(1);

        repository.save(matchRecord(teamId, opponentId, MatchResult.LOSS, 1, 3, older));
        repository.save(matchRecord(teamId, opponentId, MatchResult.WIN,  2, 0, newer));

        mockMvc.perform(get("/api/history/teams/{teamId}/matches", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].result").value("WIN"))
                .andExpect(jsonPath("$[1].result").value("LOSS"));
    }

    @Test
    void getTeamHistory_whenNoRecords_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/history/teams/{teamId}/matches", UUID.randomUUID())
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getLatest_returnsNewestRecord() throws Exception {
        UUID teamId = UUID.randomUUID();
        UUID opponentId = UUID.randomUUID();

        repository.save(matchRecord(teamId, opponentId, MatchResult.LOSS, 0, 2, OffsetDateTime.now().minusDays(10)));
        repository.save(matchRecord(teamId, opponentId, MatchResult.WIN,  3, 1, OffsetDateTime.now().minusDays(1)));

        mockMvc.perform(get("/api/history/teams/{teamId}/matches/latest", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("WIN"))
                .andExpect(jsonPath("$.goalsScored").value(3));
    }

    @Test
    void getLatest_whenNoHistory_returns404() throws Exception {
        mockMvc.perform(get("/api/history/teams/{teamId}/matches/latest", UUID.randomUUID())
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void getHeadToHeadMatches_filtersOutOtherOpponents() throws Exception {
        UUID teamId = UUID.randomUUID();
        UUID opponentA = UUID.randomUUID();
        UUID opponentB = UUID.randomUUID();

        repository.save(matchRecord(teamId, opponentA, MatchResult.WIN,  2, 0, OffsetDateTime.now().minusDays(3)));
        repository.save(matchRecord(teamId, opponentB, MatchResult.LOSS, 0, 1, OffsetDateTime.now().minusDays(2)));

        mockMvc.perform(get("/api/history/teams/{teamId}/matches/vs/{opponentId}", teamId, opponentA)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].opponentId").value(opponentA.toString()));
    }

    @Test
    void getMatchesByLeague_filtersOutOtherLeagues() throws Exception {
        UUID teamId = UUID.randomUUID();
        Long leagueA = 10L;
        Long leagueB = 20L;

        repository.save(matchRecordInLeague(teamId, leagueA, MatchResult.WIN,  2, 1));
        repository.save(matchRecordInLeague(teamId, leagueB, MatchResult.DRAW, 1, 1));

        mockMvc.perform(get("/api/history/teams/{teamId}/matches/league/{leagueId}", teamId, leagueA)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].leagueId").value(leagueA));
    }

    @Test
    void getStats_returnsCorrectAggregation() throws Exception {
        UUID teamId = UUID.randomUUID();
        UUID opponentId = UUID.randomUUID();
        OffsetDateTime base = OffsetDateTime.now().minusDays(10);

        repository.save(matchRecord(teamId, opponentId, MatchResult.WIN,  3, 1, base));
        repository.save(matchRecord(teamId, opponentId, MatchResult.WIN,  2, 0, base.plusDays(3)));
        repository.save(matchRecord(teamId, opponentId, MatchResult.LOSS, 0, 2, base.plusDays(6)));
        repository.save(matchRecord(teamId, opponentId, MatchResult.DRAW, 1, 1, base.plusDays(9)));

        mockMvc.perform(get("/api/history/teams/{teamId}/stats", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMatches").value(4))
                .andExpect(jsonPath("$.wins").value(2))
                .andExpect(jsonPath("$.losses").value(1))
                .andExpect(jsonPath("$.draws").value(1))
                .andExpect(jsonPath("$.goalsScored").value(6))
                .andExpect(jsonPath("$.goalsConceded").value(4))
                .andExpect(jsonPath("$.goalDifference").value(2))
                .andExpect(jsonPath("$.winRate").value(0.5));
    }

    @Test
    void getStats_whenNoMatches_returnsAllZeros() throws Exception {
        mockMvc.perform(get("/api/history/teams/{teamId}/stats", UUID.randomUUID())
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMatches").value(0))
                .andExpect(jsonPath("$.wins").value(0))
                .andExpect(jsonPath("$.winRate").value(0.0));
    }

    @Test
    void getStatsByLeague_isolatesLeagueRecords() throws Exception {
        UUID teamId = UUID.randomUUID();
        Long leagueA = 10L;
        Long leagueB = 20L;

        repository.save(matchRecordInLeague(teamId, leagueA, MatchResult.WIN,  3, 0));
        repository.save(matchRecordInLeague(teamId, leagueA, MatchResult.WIN,  2, 1));
        repository.save(matchRecordInLeague(teamId, leagueB, MatchResult.LOSS, 0, 4));

        mockMvc.perform(get("/api/history/teams/{teamId}/stats/league/{leagueId}", teamId, leagueA)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMatches").value(2))
                .andExpect(jsonPath("$.wins").value(2))
                .andExpect(jsonPath("$.losses").value(0))
                .andExpect(jsonPath("$.winRate").value(1.0));
    }

    @Test
    void getStatsByOpponent_isolatesOpponentRecords() throws Exception {
        UUID teamId = UUID.randomUUID();
        UUID opponentA = UUID.randomUUID();
        UUID opponentB = UUID.randomUUID();

        repository.save(matchRecord(teamId, opponentA, MatchResult.WIN,  2, 0, OffsetDateTime.now().minusDays(5)));
        repository.save(matchRecord(teamId, opponentA, MatchResult.DRAW, 1, 1, OffsetDateTime.now().minusDays(3)));
        repository.save(matchRecord(teamId, opponentB, MatchResult.WIN,  4, 0, OffsetDateTime.now().minusDays(1)));

        mockMvc.perform(get("/api/history/teams/{teamId}/stats/vs/{opponentId}", teamId, opponentA)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMatches").value(2))
                .andExpect(jsonPath("$.wins").value(1))
                .andExpect(jsonPath("$.draws").value(1));
    }

    private TeamMatchRecord matchRecord(UUID teamId, UUID opponentId, MatchResult result,
                                        int goalsScored, int goalsConceded, OffsetDateTime playedAt) {
        return TeamMatchRecord.builder()
                .teamId(teamId)
                .opponentId(opponentId)
                .leagueId(1L)
                .matchId(UUID.randomUUID())
                .goalsScored(goalsScored)
                .goalsConceded(goalsConceded)
                .result(result)
                .wasHome(true)
                .playedAt(playedAt)
                .recordedAt(OffsetDateTime.now())
                .build();
    }

    private TeamMatchRecord matchRecordInLeague(UUID teamId, Long leagueId, MatchResult result,
                                                int goalsScored, int goalsConceded) {
        return TeamMatchRecord.builder()
                .teamId(teamId)
                .opponentId(UUID.randomUUID())
                .leagueId(leagueId)
                .matchId(UUID.randomUUID())
                .goalsScored(goalsScored)
                .goalsConceded(goalsConceded)
                .result(result)
                .wasHome(true)
                .playedAt(OffsetDateTime.now().minusDays(1))
                .recordedAt(OffsetDateTime.now())
                .build();
    }
}
