package cz.muni.fi.pa165.icehockeymanager.history.service;

import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.history.repository.TeamMatchHistoryRepository;
import cz.muni.fi.pa165.icehockeymanager.history.repository.TeamMatchStatsAggregate;
import cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult;
import cz.muni.fi.pa165.icehockeymanager.history.domain.TeamMatchRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamMatchHistoryServiceTest {

    @Mock
    private TeamMatchHistoryRepository repository;

    @InjectMocks
    private TeamMatchHistoryService service;

    @Test
    void recordMatchResult_homeWin_createsCorrectRecords() {
        UUID matchId = UUID.randomUUID();
        UUID homeTeamId = UUID.randomUUID();
        UUID awayTeamId = UUID.randomUUID();
        Long leagueId = 1L;
        OffsetDateTime playedAt = OffsetDateTime.now().minusDays(1);

        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.recordMatchResult(matchId, homeTeamId, awayTeamId, leagueId, 3, 1, playedAt);

        ArgumentCaptor<TeamMatchRecord> captor = ArgumentCaptor.forClass(TeamMatchRecord.class);
        verify(repository, times(2)).save(captor.capture());

        TeamMatchRecord homeRecord = captor.getAllValues().stream()
                .filter(r -> r.getTeamId().equals(homeTeamId)).findFirst().orElseThrow();
        assertThat(homeRecord.getResult()).isEqualTo(MatchResult.WIN);
        assertThat(homeRecord.getGoalsScored()).isEqualTo(3);
        assertThat(homeRecord.getGoalsConceded()).isEqualTo(1);
        assertThat(homeRecord.isWasHome()).isTrue();
        assertThat(homeRecord.getOpponentId()).isEqualTo(awayTeamId);
        assertThat(homeRecord.getLeagueId()).isEqualTo(leagueId);
        assertThat(homeRecord.getMatchId()).isEqualTo(matchId);

        TeamMatchRecord awayRecord = captor.getAllValues().stream()
                .filter(r -> r.getTeamId().equals(awayTeamId)).findFirst().orElseThrow();
        assertThat(awayRecord.getResult()).isEqualTo(MatchResult.LOSS);
        assertThat(awayRecord.getGoalsScored()).isEqualTo(1);
        assertThat(awayRecord.getGoalsConceded()).isEqualTo(3);
        assertThat(awayRecord.isWasHome()).isFalse();
        assertThat(awayRecord.getOpponentId()).isEqualTo(homeTeamId);
    }

    @Test
    void recordMatchResult_awayWin_setsCorrectResults() {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.recordMatchResult(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                1L, 0, 2, OffsetDateTime.now().minusDays(1));

        ArgumentCaptor<TeamMatchRecord> captor = ArgumentCaptor.forClass(TeamMatchRecord.class);
        verify(repository, times(2)).save(captor.capture());

        List<TeamMatchRecord> saved = captor.getAllValues();
        assertThat(saved).extracting(TeamMatchRecord::getResult)
                .containsExactlyInAnyOrder(MatchResult.LOSS, MatchResult.WIN);
    }

    @Test
    void recordMatchResult_draw_setsBothDraw() {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.recordMatchResult(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                1L, 2, 2, OffsetDateTime.now().minusDays(1));

        ArgumentCaptor<TeamMatchRecord> captor = ArgumentCaptor.forClass(TeamMatchRecord.class);
        verify(repository, times(2)).save(captor.capture());

        assertThat(captor.getAllValues()).extracting(TeamMatchRecord::getResult)
                .containsOnly(MatchResult.DRAW);
    }

    @Test
    void findLatestByTeamId_whenNoHistory_throwsNotFoundException() {
        UUID teamId = UUID.randomUUID();
        when(repository.findFirstByTeamIdOrderByPlayedAtDesc(teamId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findLatestByTeamId(teamId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void findLatestByTeamId_whenExists_returnsRecord() {
        UUID teamId = UUID.randomUUID();
        TeamMatchRecord record = TeamMatchRecord.builder().id(UUID.randomUUID()).teamId(teamId).build();
        when(repository.findFirstByTeamIdOrderByPlayedAtDesc(teamId)).thenReturn(Optional.of(record));

        assertThat(service.findLatestByTeamId(teamId)).isSameAs(record);
    }

    @Test
    void getStats_returnsRawFromRepository() {
        UUID teamId = UUID.randomUUID();
        TeamMatchStatsAggregate raw = new TeamMatchStatsAggregate(10L, 6, 3, 1, 20, 12);
        when(repository.aggregateByTeamId(teamId)).thenReturn(raw);

        assertThat(service.getStats(teamId)).isSameAs(raw);
    }

    @Test
    void getStats_whenNoMatches_returnsZeroRaw() {
        UUID teamId = UUID.randomUUID();
        TeamMatchStatsAggregate raw = new TeamMatchStatsAggregate(0L, 0, 0, 0, 0, 0);
        when(repository.aggregateByTeamId(teamId)).thenReturn(raw);

        assertThat(service.getStats(teamId)).isSameAs(raw);
    }

    @Test
    void getStatsByLeague_delegatesToCorrectRepoMethod() {
        UUID teamId = UUID.randomUUID();
        Long leagueId = 1L;
        TeamMatchStatsAggregate raw = new TeamMatchStatsAggregate(5L, 3, 1, 1, 10, 6);
        when(repository.aggregateByTeamIdAndLeagueId(teamId, leagueId)).thenReturn(raw);

        assertThat(service.getStatsByLeague(teamId, leagueId)).isSameAs(raw);
        verify(repository).aggregateByTeamIdAndLeagueId(teamId, leagueId);
        verify(repository, never()).aggregateByTeamId(any());
    }

    @Test
    void getStatsByOpponent_delegatesToCorrectRepoMethod() {
        UUID teamId = UUID.randomUUID();
        UUID opponentId = UUID.randomUUID();
        TeamMatchStatsAggregate raw = new TeamMatchStatsAggregate(3L, 1, 1, 1, 5, 5);
        when(repository.aggregateByTeamIdAndOpponentId(teamId, opponentId)).thenReturn(raw);

        assertThat(service.getStatsByOpponent(teamId, opponentId)).isSameAs(raw);
        verify(repository).aggregateByTeamIdAndOpponentId(teamId, opponentId);
    }
}
