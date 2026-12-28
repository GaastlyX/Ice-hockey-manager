package cz.muni.fi.pa165.icehockeymanager.history.service;

import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.history.repository.TeamMatchHistoryRepository;
import cz.muni.fi.pa165.icehockeymanager.history.repository.TeamMatchStatsAggregate;import cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult;
import cz.muni.fi.pa165.icehockeymanager.history.domain.TeamMatchRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamMatchHistoryService {

    private final TeamMatchHistoryRepository repository;

    @Transactional
    public void recordMatchResult(
            UUID matchId,
            UUID homeTeamId,
            UUID awayTeamId,
            Long leagueId,
            int homeScore,
            int awayScore,
            OffsetDateTime playedAt
    ) {
        repository.save(TeamMatchRecord.builder()
                .matchId(matchId)
                .teamId(homeTeamId)
                .opponentId(awayTeamId)
                .leagueId(leagueId)
                .goalsScored(homeScore)
                .goalsConceded(awayScore)
                .result(determineResult(homeScore, awayScore))
                .wasHome(true)
                .playedAt(playedAt)
                .build());

        repository.save(TeamMatchRecord.builder()
                .matchId(matchId)
                .teamId(awayTeamId)
                .opponentId(homeTeamId)
                .leagueId(leagueId)
                .goalsScored(awayScore)
                .goalsConceded(homeScore)
                .result(determineResult(awayScore, homeScore))
                .wasHome(false)
                .playedAt(playedAt)
                .build());
    }

    @Transactional(readOnly = true)
    public List<TeamMatchRecord> findByTeamId(UUID teamId) {
        return repository.findByTeamIdOrderByPlayedAtDesc(teamId);
    }

    @Transactional(readOnly = true)
    public List<TeamMatchRecord> findByTeamIdAndOpponent(UUID teamId, UUID opponentId) {
        return repository.findByTeamIdAndOpponentIdOrderByPlayedAtDesc(teamId, opponentId);
    }

    @Transactional(readOnly = true)
    public List<TeamMatchRecord> findByTeamIdAndLeague(UUID teamId, Long leagueId) {
        return repository.findByTeamIdAndLeagueIdOrderByPlayedAtDesc(teamId, leagueId);
    }

    @Transactional(readOnly = true)
    public TeamMatchRecord findLatestByTeamId(UUID teamId) {
        return repository.findFirstByTeamIdOrderByPlayedAtDesc(teamId)
                .orElseThrow(() -> new NotFoundException("No match history found for team " + teamId));
    }

    @Transactional(readOnly = true)
    public TeamMatchStatsAggregate getStats(UUID teamId) {
        return repository.aggregateByTeamId(teamId);
    }

    @Transactional(readOnly = true)
    public TeamMatchStatsAggregate getStatsByLeague(UUID teamId, Long leagueId) {
        return repository.aggregateByTeamIdAndLeagueId(teamId, leagueId);
    }


    @Transactional(readOnly = true)
    public TeamMatchStatsAggregate getStatsByOpponent(UUID teamId, UUID opponentId) {
        return repository.aggregateByTeamIdAndOpponentId(teamId, opponentId);
    }

    private MatchResult determineResult(int scored, int conceded) {
        if (scored > conceded) return MatchResult.WIN;
        if (scored < conceded) return MatchResult.LOSS;
        return MatchResult.DRAW;
    }
}
