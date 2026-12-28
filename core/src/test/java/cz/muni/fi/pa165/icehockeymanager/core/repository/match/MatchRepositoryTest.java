package cz.muni.fi.pa165.icehockeymanager.core.repository.match;

import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.Match;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.MatchEndingType;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.repository.league.LeagueRepository;
import cz.muni.fi.pa165.icehockeymanager.core.repository.team.TeamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class MatchRepositoryTest {

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private LeagueRepository leagueRepository;

    private League league1;
    private League league2;
    private Team teamA;
    private Team teamB;
    private Team teamC;

    @BeforeEach
    void setUp() {
        league1 = leagueRepository.save(League.builder().name("League 1").build());
        league2 = leagueRepository.save(League.builder().name("League 2").build());
        teamA = teamRepository.save(Team.builder().name("Team A").build());
        teamB = teamRepository.save(Team.builder().name("Team B").build());
        teamC = teamRepository.save(Team.builder().name("Team C").build());
    }

    @Test
    void findByLeagueId_matchesExist_returnsOnlyMatchesForLeague() {
        matchRepository.save(match(teamA, teamB, league1, null));
        matchRepository.save(match(teamA, teamB, league1, null));
        matchRepository.save(match(teamA, teamB, league2, null));

        List<Match> result = matchRepository.findByLeague_Id(league1.getId());

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(m -> m.getLeague().getId().equals(league1.getId()));
    }

    @Test
    void findByLeagueId_noMatches_returnsEmptyList() {
        League emptyLeague = leagueRepository.save(League.builder().name("Empty").build());
        assertThat(matchRepository.findByLeague_Id(emptyLeague.getId())).isEmpty();
    }

    @Test
    void findByLeagueIdAndMatchEndingTypeIsNotNull_returnsOnlyPlayedMatches() {
        matchRepository.save(match(teamA, teamB, league1, null));
        matchRepository.save(match(teamA, teamB, league1, MatchEndingType.REGULAR));
        matchRepository.save(match(teamA, teamB, league1, MatchEndingType.OVERTIME));

        List<Match> result = matchRepository.findByLeague_IdAndMatchEndingTypeIsNotNull(league1.getId());

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(m -> m.getMatchEndingType() != null);
    }

    @Test
    void findByLeagueIdAndMatchEndingTypeIsNotNull_noPlayedMatches_returnsEmptyList() {
        matchRepository.save(match(teamA, teamB, league1, null));

        assertThat(matchRepository.findByLeague_IdAndMatchEndingTypeIsNotNull(league1.getId())).isEmpty();
    }

    @Test
    void findByTeamId_returnsMatchesWhereTeamIsHomeOrAway() {
        matchRepository.save(match(teamA, teamB, league1, null));
        matchRepository.save(match(teamB, teamA, league1, null));
        matchRepository.save(match(teamB, teamC, league1, null));

        List<Match> result = matchRepository.findByTeamId(teamA.getId());

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(m ->
                m.getHomeTeam().getId().equals(teamA.getId()) || m.getAwayTeam().getId().equals(teamA.getId()));
    }

    @Test
    void findByTeamId_teamNotInAnyMatch_returnsEmptyList() {
        Team lonely = teamRepository.save(Team.builder().name("Lonely").build());
        assertThat(matchRepository.findByTeamId(lonely.getId())).isEmpty();
    }

    private Match match(Team home, Team away, League league, MatchEndingType endingType) {
        Match m = new Match();
        m.setHomeTeam(home);
        m.setAwayTeam(away);
        m.setLeague(league);
        m.setMatchDateTime(OffsetDateTime.now(ZoneOffset.UTC).plusDays(1));
        m.setMatchEndingType(endingType);
        return m;
    }
}
