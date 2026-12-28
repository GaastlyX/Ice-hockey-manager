package cz.muni.fi.pa165.icehockeymanager.core.repository.team;


import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TeamRepository extends JpaRepository<Team, UUID> {

    List<Team> findByName(String name);

    List<Team> findByLeague_Id(Long leagueId);

    Optional<Team> findByManagerId(UUID managerId);
}