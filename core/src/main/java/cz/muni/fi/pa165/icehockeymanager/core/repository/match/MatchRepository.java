package cz.muni.fi.pa165.icehockeymanager.core.repository.match;

import cz.muni.fi.pa165.icehockeymanager.core.domain.match.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

@Repository
public interface MatchRepository extends JpaRepository<Match, UUID> {

    List<Match> findByLeague_Id(Long leagueId);

    List<Match> findByLeague_IdAndMatchEndingTypeIsNotNull(Long leagueId);

    @Query("SELECT m FROM Match m WHERE m.homeTeam.id = :teamId OR m.awayTeam.id = :teamId")
    List<Match> findByTeamId(@Param("teamId") UUID teamId);

}
