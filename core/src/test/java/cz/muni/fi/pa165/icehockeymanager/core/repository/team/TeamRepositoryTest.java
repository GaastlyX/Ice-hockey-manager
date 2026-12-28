package cz.muni.fi.pa165.icehockeymanager.core.repository.team;

import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.repository.league.LeagueRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class TeamRepositoryTest {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private LeagueRepository leagueRepository;

    @Test
    void findByName_nameExists_returnsTeams() {
        Team team = Team.builder().name("Test Team").build();
        teamRepository.save(team);

        List<Team> result = teamRepository.findByName("Test Team");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Test Team");
    }

    @Test
    void findByName_nameDoesNotExist_returnsEmptyList() {
        assertThat(teamRepository.findByName("Non Existent")).isEmpty();
    }

    @Test
    void findByLeagueId_returnsTeamsInLeague() {
        League league = leagueRepository.save(League.builder().name("Test League").build());
        Team inLeague = Team.builder().name("In League").league(league).build();
        Team notInLeague = Team.builder().name("Not In League").build();
        teamRepository.save(inLeague);
        teamRepository.save(notInLeague);

        List<Team> result = teamRepository.findByLeague_Id(league.getId());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("In League");
    }

    @Test
    void findByManagerId_returnsTeamManagedByUser() {
        UUID managerId = UUID.randomUUID();
        Team managed = Team.builder().name("Managed").managerId(managerId).build();
        Team unmanaged = Team.builder().name("Unmanaged").build();
        teamRepository.save(managed);
        teamRepository.save(unmanaged);

        Optional<Team> result = teamRepository.findByManagerId(managerId);

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Managed");
    }

    @Test
    void findByManagerId_noMatch_returnsEmpty() {
        assertThat(teamRepository.findByManagerId(UUID.randomUUID())).isEmpty();
    }

    @Test
    void save_and_findById_persistsTeam() {
        Team team = Team.builder().name("Persisted Team").build();

        teamRepository.save(team);

        assertThat(teamRepository.findById(team.getId())).isPresent();
        assertThat(teamRepository.findById(team.getId()).get().getName()).isEqualTo("Persisted Team");
    }

    @Test
    void delete_removesTeam() {
        Team team = Team.builder().name("To Delete").build();
        teamRepository.save(team);

        teamRepository.deleteById(team.getId());

        assertThat(teamRepository.findById(team.getId())).isEmpty();
    }
}
