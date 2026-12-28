package cz.muni.fi.pa165.icehockeymanager.history.facade;

import cz.muni.fi.pa165.icehockeymanager.history.repository.TeamMatchStatsAggregate;
import cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult;
import cz.muni.fi.pa165.icehockeymanager.history.domain.TeamMatchRecord;
import cz.muni.fi.pa165.icehockeymanager.history.dto.TeamMatchRecordDto;
import cz.muni.fi.pa165.icehockeymanager.history.dto.TeamMatchStatsDto;
import cz.muni.fi.pa165.icehockeymanager.history.mappers.TeamMatchRecordMapper;
import cz.muni.fi.pa165.icehockeymanager.history.service.TeamMatchHistoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamMatchHistoryFacadeTest {

    @Mock
    private TeamMatchHistoryService service;

    @Mock
    private TeamMatchRecordMapper mapper;

    @InjectMocks
    private TeamMatchHistoryFacade facade;

    @Test
    void findByTeamId_delegatesAndMapsResults() {
        UUID teamId = UUID.randomUUID();
        TeamMatchRecord entity = buildEntity(teamId);
        TeamMatchRecordDto dto = buildDto(teamId);

        when(service.findByTeamId(teamId)).thenReturn(List.of(entity));
        when(mapper.mapToTeamMatchRecordDto(entity)).thenReturn(dto);

        List<TeamMatchRecordDto> result = facade.findByTeamId(teamId);

        assertThat(result).containsExactly(dto);
        verify(service).findByTeamId(teamId);
        verify(mapper).mapToTeamMatchRecordDto(entity);
    }

    @Test
    void findByTeamIdAndOpponent_delegatesAndMapsResults() {
        UUID teamId = UUID.randomUUID();
        UUID opponentId = UUID.randomUUID();
        TeamMatchRecord entity = buildEntity(teamId);
        TeamMatchRecordDto dto = buildDto(teamId);

        when(service.findByTeamIdAndOpponent(teamId, opponentId)).thenReturn(List.of(entity));
        when(mapper.mapToTeamMatchRecordDto(entity)).thenReturn(dto);

        List<TeamMatchRecordDto> result = facade.findByTeamIdAndOpponent(teamId, opponentId);

        assertThat(result).containsExactly(dto);
        verify(service).findByTeamIdAndOpponent(teamId, opponentId);
    }

    @Test
    void findByTeamIdAndLeague_delegatesAndMapsResults() {
        UUID teamId = UUID.randomUUID();
        Long leagueId = 1L;
        TeamMatchRecord entity = buildEntity(teamId);
        TeamMatchRecordDto dto = buildDto(teamId);

        when(service.findByTeamIdAndLeague(teamId, leagueId)).thenReturn(List.of(entity));
        when(mapper.mapToTeamMatchRecordDto(entity)).thenReturn(dto);

        List<TeamMatchRecordDto> result = facade.findByTeamIdAndLeague(teamId, leagueId);

        assertThat(result).containsExactly(dto);
        verify(service).findByTeamIdAndLeague(teamId, leagueId);
    }

    @Test
    void findLatestByTeamId_delegatesAndMapsResult() {
        UUID teamId = UUID.randomUUID();
        TeamMatchRecord entity = buildEntity(teamId);
        TeamMatchRecordDto dto = buildDto(teamId);

        when(service.findLatestByTeamId(teamId)).thenReturn(entity);
        when(mapper.mapToTeamMatchRecordDto(entity)).thenReturn(dto);

        TeamMatchRecordDto result = facade.findLatestByTeamId(teamId);

        assertThat(result).isSameAs(dto);
        verify(service).findLatestByTeamId(teamId);
        verify(mapper).mapToTeamMatchRecordDto(entity);
    }

    @Test
    void getStats_delegatesAndMapsResult() {
        UUID teamId = UUID.randomUUID();
        TeamMatchStatsAggregate raw = new TeamMatchStatsAggregate(5L, 3, 1, 1, 10, 6);
        TeamMatchStatsDto dto = new TeamMatchStatsDto(teamId, 5, 3, 1, 1, 10, 6, 4, 0.6);
        when(service.getStats(teamId)).thenReturn(raw);
        when(mapper.mapToTeamMatchStatsDto(teamId, raw)).thenReturn(dto);

        TeamMatchStatsDto result = facade.getStats(teamId);

        assertThat(result).isSameAs(dto);
        verify(service).getStats(teamId);
        verify(mapper).mapToTeamMatchStatsDto(teamId, raw);
    }

    @Test
    void getStatsByLeague_delegatesAndMapsResult() {
        UUID teamId = UUID.randomUUID();
        Long leagueId = 1L;
        TeamMatchStatsAggregate raw = new TeamMatchStatsAggregate(3L, 2, 1, 0, 7, 4);
        TeamMatchStatsDto dto = new TeamMatchStatsDto(teamId, 3, 2, 1, 0, 7, 4, 3, 0.667);
        when(service.getStatsByLeague(teamId, leagueId)).thenReturn(raw);
        when(mapper.mapToTeamMatchStatsDto(teamId, raw)).thenReturn(dto);

        TeamMatchStatsDto result = facade.getStatsByLeague(teamId, leagueId);

        assertThat(result).isSameAs(dto);
        verify(service).getStatsByLeague(teamId, leagueId);
        verify(mapper).mapToTeamMatchStatsDto(teamId, raw);
    }

    @Test
    void getStatsByOpponent_delegatesAndMapsResult() {
        UUID teamId = UUID.randomUUID();
        UUID opponentId = UUID.randomUUID();
        TeamMatchStatsAggregate raw = new TeamMatchStatsAggregate(2L, 1, 0, 1, 4, 3);
        TeamMatchStatsDto dto = new TeamMatchStatsDto(teamId, 2, 1, 0, 1, 4, 3, 1, 0.5);
        when(service.getStatsByOpponent(teamId, opponentId)).thenReturn(raw);
        when(mapper.mapToTeamMatchStatsDto(teamId, raw)).thenReturn(dto);

        TeamMatchStatsDto result = facade.getStatsByOpponent(teamId, opponentId);

        assertThat(result).isSameAs(dto);
        verify(service).getStatsByOpponent(teamId, opponentId);
        verify(mapper).mapToTeamMatchStatsDto(teamId, raw);
    }

    private TeamMatchRecord buildEntity(UUID teamId) {
        return TeamMatchRecord.builder()
                .id(UUID.randomUUID())
                .teamId(teamId)
                .opponentId(UUID.randomUUID())
                .leagueId(1L)
                .matchId(UUID.randomUUID())
                .goalsScored(2)
                .goalsConceded(1)
                .result(MatchResult.WIN)
                .wasHome(true)
                .playedAt(OffsetDateTime.now().minusDays(1))
                .recordedAt(OffsetDateTime.now())
                .build();
    }

    private TeamMatchRecordDto buildDto(UUID teamId) {
        return new TeamMatchRecordDto(
                UUID.randomUUID(), teamId, UUID.randomUUID(), 1L, UUID.randomUUID(),
                2, 1, MatchResult.WIN, true,
                OffsetDateTime.now().minusDays(1), OffsetDateTime.now()
        );
    }
}
