package cz.muni.fi.pa165.icehockeymanager.core.repository.player;

import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.repository.team.TeamRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class PlayerRepositoryTest {

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private TeamRepository teamRepository;

    private Player basePlayer(String name, String nationality, Position position) {
        return Player.builder()
                .name(name)
                .nationality(nationality)
                .position(position)
                .age(25)
                .shootingAccuracy(80)
                .speed(75)
                .endurance(70)
                .defensiveAbility(60)
                .currentForm(75)
                .build();
    }

    @Test
    void findByPosition_positionExists_returnsPlayers() {
        playerRepository.save(basePlayer("Forward Player", "USA", Position.FORWARD));

        List<Player> result = playerRepository.findByPosition(Position.FORWARD);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPosition()).isEqualTo(Position.FORWARD);
    }

    @Test
    void findByPosition_positionDoesNotExist_returnsEmptyList() {
        assertThat(playerRepository.findByPosition(Position.DEFENDER)).isEmpty();
    }

    @Test
    void findByTeamId_playersOnTeam_returnsTeamPlayers() {
        Team team = teamRepository.save(Team.builder().name("Test Team").build());

        Player p1 = basePlayer("Player 1", "USA", Position.FORWARD);
        p1.setTeam(team);
        playerRepository.save(p1);

        Player p2 = basePlayer("Player 2", "Canada", Position.DEFENDER);
        playerRepository.save(p2);

        List<Player> result = playerRepository.findByTeam_Id(team.getId());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Player 1");
    }

    @Test
    void findByTeamId_noPlayersOnTeam_returnsEmpty() {
        Team team = teamRepository.save(Team.builder().name("Empty Team").build());

        Player p = basePlayer("Free Agent", "Czech", Position.FORWARD);
        playerRepository.save(p);

        List<Player> result = playerRepository.findByTeam_Id(team.getId());

        assertThat(result).isEmpty();
    }

    @Test
    void findByTeamIdIsNull_returnsOnlyFreeAgents() {
        Team team = teamRepository.save(Team.builder().name("Test Team").build());

        Player teamPlayer = basePlayer("Team Player", "USA", Position.FORWARD);
        teamPlayer.setTeam(team);
        playerRepository.save(teamPlayer);

        Player freeAgent = basePlayer("Free Agent", "Sweden", Position.GOALKEEPER);
        playerRepository.save(freeAgent);

        List<Player> result = playerRepository.findByTeamIsNull();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Free Agent");
    }

    @Test
    void countByTeamId_returnsCorrectCount() {
        Team team = teamRepository.save(Team.builder().name("Counting Team").build());
        Team other = teamRepository.save(Team.builder().name("Other Team").build());

        Player p1 = basePlayer("Player A", "USA", Position.FORWARD);
        p1.setTeam(team);
        playerRepository.save(p1);

        Player p2 = basePlayer("Player B", "Canada", Position.DEFENDER);
        p2.setTeam(team);
        playerRepository.save(p2);

        Player p3 = basePlayer("Other Player", "Sweden", Position.GOALKEEPER);
        p3.setTeam(other);
        playerRepository.save(p3);

        assertThat(playerRepository.countByTeam_Id(team.getId())).isEqualTo(2);
    }

    @Test
    void save_and_findById_persistsPlayer() {
        Player player = basePlayer("Persisted Player", "Czech", Position.FORWARD);

        playerRepository.save(player);

        assertThat(playerRepository.findById(player.getId())).isPresent();
        assertThat(playerRepository.findById(player.getId()).get().getName()).isEqualTo("Persisted Player");
    }

    @Test
    void delete_removesPlayer() {
        Player player = basePlayer("To Delete", "Slovakia", Position.DEFENDER);
        playerRepository.save(player);

        playerRepository.deleteById(player.getId());

        assertThat(playerRepository.findById(player.getId())).isEmpty();
    }
}
