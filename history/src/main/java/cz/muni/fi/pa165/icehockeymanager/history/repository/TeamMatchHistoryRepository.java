package cz.muni.fi.pa165.icehockeymanager.history.repository;

import cz.muni.fi.pa165.icehockeymanager.history.domain.TeamMatchRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TeamMatchHistoryRepository extends JpaRepository<TeamMatchRecord, UUID> {

    List<TeamMatchRecord> findByTeamIdOrderByPlayedAtDesc(UUID teamId);

    List<TeamMatchRecord> findByTeamIdAndLeagueIdOrderByPlayedAtDesc(UUID teamId, Long leagueId);

    List<TeamMatchRecord> findByTeamIdAndOpponentIdOrderByPlayedAtDesc(UUID teamId, UUID opponentId);

    Optional<TeamMatchRecord> findFirstByTeamIdOrderByPlayedAtDesc(UUID teamId);

    @Query("""
            SELECT new cz.muni.fi.pa165.icehockeymanager.history.repository.TeamMatchStatsAggregate(
                COUNT(r),
                COALESCE(SUM(CASE WHEN r.result = cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult.WIN  THEN 1 ELSE 0 END), 0),
                COALESCE(SUM(CASE WHEN r.result = cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult.LOSS THEN 1 ELSE 0 END), 0),
                COALESCE(SUM(CASE WHEN r.result = cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult.DRAW THEN 1 ELSE 0 END), 0),
                COALESCE(SUM(r.goalsScored),   0),
                COALESCE(SUM(r.goalsConceded), 0)
            )
            FROM TeamMatchRecord r WHERE r.teamId = :teamId
            """)
    TeamMatchStatsAggregate aggregateByTeamId(@Param("teamId") UUID teamId);

    @Query("""
            SELECT new cz.muni.fi.pa165.icehockeymanager.history.repository.TeamMatchStatsAggregate(
                COUNT(r),
                COALESCE(SUM(CASE WHEN r.result = cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult.WIN  THEN 1 ELSE 0 END), 0),
                COALESCE(SUM(CASE WHEN r.result = cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult.LOSS THEN 1 ELSE 0 END), 0),
                COALESCE(SUM(CASE WHEN r.result = cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult.DRAW THEN 1 ELSE 0 END), 0),
                COALESCE(SUM(r.goalsScored),   0),
                COALESCE(SUM(r.goalsConceded), 0)
            )
            FROM TeamMatchRecord r WHERE r.teamId = :teamId AND r.leagueId = :leagueId
            """)
    TeamMatchStatsAggregate aggregateByTeamIdAndLeagueId(@Param("teamId") UUID teamId, @Param("leagueId") Long leagueId);

    @Query("""
            SELECT new cz.muni.fi.pa165.icehockeymanager.history.repository.TeamMatchStatsAggregate(
                COUNT(r),
                COALESCE(SUM(CASE WHEN r.result = cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult.WIN  THEN 1 ELSE 0 END), 0),
                COALESCE(SUM(CASE WHEN r.result = cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult.LOSS THEN 1 ELSE 0 END), 0),
                COALESCE(SUM(CASE WHEN r.result = cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult.DRAW THEN 1 ELSE 0 END), 0),
                COALESCE(SUM(r.goalsScored),   0),
                COALESCE(SUM(r.goalsConceded), 0)
            )
            FROM TeamMatchRecord r WHERE r.teamId = :teamId AND r.opponentId = :opponentId
            """)
    TeamMatchStatsAggregate aggregateByTeamIdAndOpponentId(@Param("teamId") UUID teamId, @Param("opponentId") UUID opponentId);
}
