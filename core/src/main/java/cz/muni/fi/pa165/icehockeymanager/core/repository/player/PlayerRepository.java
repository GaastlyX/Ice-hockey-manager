package cz.muni.fi.pa165.icehockeymanager.core.repository.player;


import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PlayerRepository extends JpaRepository<Player, UUID> {

    List<Player> findByPosition(Position position);

    List<Player> findByTeam_Id(UUID teamId);

    List<Player> findByTeamIsNull();

    int countByTeam_Id(UUID teamId);
}