package cz.muni.fi.pa165.icehockeymanager.core.repository.league;

import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.LeagueSettings;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.LeagueState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class LeagueRepositoryTest {

    @Autowired
    private LeagueRepository leagueRepository;

    private League createLeague(LeagueState state) {
        League league = new League();
        LeagueSettings settings = new LeagueSettings();
        settings.setMinRosterSize(18);
        settings.setMaxRosterSize(20);
        settings.setSalaryCap(5_000_000);
        settings.setTransferWindowStart(LocalDate.now());
        settings.setTransferWindowEnd(LocalDate.now().plusDays(10));
        league.setName("Test League");
        league.setLeagueState(state);
        league.setSettings(settings);
        return league;
    }

    @Test
    @DisplayName("findOneByLeagueState returns league with matching state")
    void findOneByLeagueState_shouldReturnLeague() {
        League league = createLeague(LeagueState.ACTIVE);

        leagueRepository.save(league);

        Optional<League> result =
                leagueRepository.findOneByLeagueState(LeagueState.ACTIVE);

        assertThat(result).isPresent();
        assertThat(result.get().getLeagueState())
                .isEqualTo(LeagueState.ACTIVE);
    }

    @Test
    @DisplayName("findOneByLeagueState returns empty when no league matches")
    void findOneByLeagueState_shouldReturnEmpty_whenNoMatch() {
        League league = createLeague(LeagueState.FINISHED);

        leagueRepository.save(league);

        Optional<League> result =
                leagueRepository.findOneByLeagueState(LeagueState.ACTIVE);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("existsByLeagueStateIn returns true if any state matches")
    void existsByLeagueStateIn_shouldReturnTrue() {
        League league = createLeague(LeagueState.ACTIVE);

        leagueRepository.save(league);

        boolean result = leagueRepository.existsByLeagueStateIn(
                List.of(LeagueState.ACTIVE, LeagueState.FINISHED)
        );

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("existsByLeagueStateIn returns false if no state matches")
    void existsByLeagueStateIn_shouldReturnFalse() {
        League league = createLeague(LeagueState.FINISHED);

        leagueRepository.save(league);

        boolean result = leagueRepository.existsByLeagueStateIn(
                List.of(LeagueState.ACTIVE)
        );

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("findFirstByOrderByIdDesc returns league with highest id")
    void findFirstByOrderByIdDesc_shouldReturnLatestLeague() {
        leagueRepository.save(createLeague(LeagueState.FINISHED));
        League latestLeague = leagueRepository.save(createLeague(LeagueState.PENDING));

        Optional<League> result = leagueRepository.findFirstByOrderByIdDesc();

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(latestLeague.getId());
    }
}
