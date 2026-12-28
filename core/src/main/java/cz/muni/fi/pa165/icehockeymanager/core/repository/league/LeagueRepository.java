package cz.muni.fi.pa165.icehockeymanager.core.repository.league;


import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.LeagueState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeagueRepository extends JpaRepository<League, Long> {

    @Query("""
        SELECT l
        FROM League l
        WHERE l.leagueState = :state
    """)
    Optional<League> findOneByLeagueState(
            @Param("state") LeagueState state
    );

    @Query("""
        SELECT COUNT(l) > 0
        FROM League l
        WHERE l.leagueState IN :states
    """)
    boolean existsByLeagueStateIn(
            @Param("states") List<LeagueState> states
    );

    Optional<League> findFirstByOrderByIdDesc();
}
