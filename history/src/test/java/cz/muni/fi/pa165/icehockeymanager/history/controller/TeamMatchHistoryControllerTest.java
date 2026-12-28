package cz.muni.fi.pa165.icehockeymanager.history.controller;

import cz.muni.fi.pa165.icehockeymanager.common.exception.GlobalExceptionHandler;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.history.config.SecurityConfig;
import cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult;
import cz.muni.fi.pa165.icehockeymanager.history.dto.TeamMatchRecordDto;
import cz.muni.fi.pa165.icehockeymanager.history.dto.TeamMatchStatsDto;
import cz.muni.fi.pa165.icehockeymanager.history.facade.TeamMatchHistoryFacade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TeamMatchHistoryRestController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class TeamMatchHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TeamMatchHistoryFacade facade;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void getTeamHistory_returnsMatchList() throws Exception {
        UUID teamId = UUID.randomUUID();
        UUID opponentId = UUID.randomUUID();
        List<TeamMatchRecordDto> records = List.of(matchDto(teamId, opponentId, 1L, MatchResult.WIN));

        when(facade.findByTeamId(teamId)).thenReturn(records);

        mockMvc.perform(get("/api/history/teams/{teamId}/matches", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].teamId").value(teamId.toString()))
                .andExpect(jsonPath("$[0].result").value("WIN"));
    }

    @Test
    void getTeamHistory_whenEmpty_returnsEmptyList() throws Exception {
        UUID teamId = UUID.randomUUID();
        when(facade.findByTeamId(teamId)).thenReturn(List.of());

        mockMvc.perform(get("/api/history/teams/{teamId}/matches", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getLatest_returnsRecord() throws Exception {
        UUID teamId = UUID.randomUUID();
        TeamMatchRecordDto dto = matchDto(teamId, UUID.randomUUID(), 1L, MatchResult.LOSS);
        when(facade.findLatestByTeamId(teamId)).thenReturn(dto);

        mockMvc.perform(get("/api/history/teams/{teamId}/matches/latest", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("LOSS"));
    }

    @Test
    void getLatest_whenNoHistory_returns404() throws Exception {
        UUID teamId = UUID.randomUUID();
        when(facade.findLatestByTeamId(teamId))
                .thenThrow(new NotFoundException("No match history found for team " + teamId));

        mockMvc.perform(get("/api/history/teams/{teamId}/matches/latest", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void getMatchesByLeague_returnsFilteredList() throws Exception {
        UUID teamId = UUID.randomUUID();
        Long leagueId = 1L;
        List<TeamMatchRecordDto> records = List.of(matchDto(teamId, UUID.randomUUID(), leagueId, MatchResult.DRAW));

        when(facade.findByTeamIdAndLeague(teamId, leagueId)).thenReturn(records);

        mockMvc.perform(get("/api/history/teams/{teamId}/matches/league/{leagueId}", teamId, leagueId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].leagueId").value(leagueId));
    }

    @Test
    void getHeadToHeadMatches_returnsFilteredList() throws Exception {
        UUID teamId = UUID.randomUUID();
        UUID opponentId = UUID.randomUUID();
        List<TeamMatchRecordDto> records = List.of(matchDto(teamId, opponentId, 1L, MatchResult.WIN));

        when(facade.findByTeamIdAndOpponent(teamId, opponentId)).thenReturn(records);

        mockMvc.perform(get("/api/history/teams/{teamId}/matches/vs/{opponentId}", teamId, opponentId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].opponentId").value(opponentId.toString()));
    }

    @Test
    void getStats_returnsAggregatedStats() throws Exception {
        UUID teamId = UUID.randomUUID();
        TeamMatchStatsDto stats = new TeamMatchStatsDto(teamId, 10, 6, 3, 1, 20, 12, 8, 0.6);

        when(facade.getStats(teamId)).thenReturn(stats);

        mockMvc.perform(get("/api/history/teams/{teamId}/stats", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMatches").value(10))
                .andExpect(jsonPath("$.wins").value(6))
                .andExpect(jsonPath("$.losses").value(3))
                .andExpect(jsonPath("$.draws").value(1))
                .andExpect(jsonPath("$.goalDifference").value(8))
                .andExpect(jsonPath("$.winRate").value(0.6));
    }

    @Test
    void getStatsByLeague_returnsLeagueStats() throws Exception {
        UUID teamId = UUID.randomUUID();
        Long leagueId = 1L;
        TeamMatchStatsDto stats = new TeamMatchStatsDto(teamId, 5, 3, 1, 1, 10, 6, 4, 0.6);

        when(facade.getStatsByLeague(teamId, leagueId)).thenReturn(stats);

        mockMvc.perform(get("/api/history/teams/{teamId}/stats/league/{leagueId}", teamId, leagueId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMatches").value(5))
                .andExpect(jsonPath("$.wins").value(3));
    }

    @Test
    void getStatsByOpponent_returnsHeadToHeadStats() throws Exception {
        UUID teamId = UUID.randomUUID();
        UUID opponentId = UUID.randomUUID();
        TeamMatchStatsDto stats = new TeamMatchStatsDto(teamId, 3, 1, 1, 1, 5, 5, 0, 0.333);

        when(facade.getStatsByOpponent(teamId, opponentId)).thenReturn(stats);

        mockMvc.perform(get("/api/history/teams/{teamId}/stats/vs/{opponentId}", teamId, opponentId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goalDifference").value(0))
                .andExpect(jsonPath("$.totalMatches").value(3));
    }

    private TeamMatchRecordDto matchDto(UUID teamId, UUID opponentId, Long leagueId, MatchResult result) {
        return new TeamMatchRecordDto(
                UUID.randomUUID(),
                teamId,
                opponentId,
                leagueId,
                UUID.randomUUID(),
                2,
                1,
                result,
                true,
                OffsetDateTime.now().minusDays(1),
                OffsetDateTime.now()
        );
    }
}
