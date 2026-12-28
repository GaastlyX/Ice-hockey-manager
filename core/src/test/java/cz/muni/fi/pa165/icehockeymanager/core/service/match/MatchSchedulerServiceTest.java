package cz.muni.fi.pa165.icehockeymanager.core.service.match;

import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.Match;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class MatchSchedulerServiceTest {

    private MatchSchedulerService scheduler;
    private League league;

    @BeforeEach
    void setUp() {
        scheduler = new MatchSchedulerService();
        league = League.builder().id(1L).name("Test League").build();
    }

    private List<Team> teams(int count) {
        List<Team> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(Team.builder().id(UUID.randomUUID()).name("Team " + i).build());
        }
        return list;
    }

    @Test
    void schedule_twoTeams_returnsCorrectMatchCount() {
        List<Team> teams = teams(2);

        List<Match> matches = scheduler.schedule(league, teams, LocalDate.now());

        assertThat(matches).hasSize(2);
        assertThat(matches.get(0).getHomeTeam().getId()).isEqualTo(matches.get(1).getAwayTeam().getId());
        assertThat(matches.get(0).getAwayTeam().getId()).isEqualTo(matches.get(1).getHomeTeam().getId());
    }

    @Test
    void schedule_fourTeams_returnsCorrectMatchCount() {
        assertThat(scheduler.schedule(league, teams(4), LocalDate.now())).hasSize(4 * 3);
    }

    @Test
    void schedule_oddNumberOfTeams_returnsCorrectMatchCount() {
        assertThat(scheduler.schedule(league, teams(3), LocalDate.now())).hasSize(3 * 2);
    }

    @Test
    void schedule_eachTeamPair_hasExactlyOneHomeAndOneAwayMatch() {
        List<Team> teamList = teams(3);

        Map<Set<UUID>, List<Match>> byPair = scheduler.schedule(league, teamList, LocalDate.now()).stream()
                .collect(Collectors.groupingBy(m -> Set.of(m.getHomeTeam().getId(), m.getAwayTeam().getId())));

        byPair.values().forEach(pairMatches -> {
            assertThat(pairMatches).hasSize(2);
            assertThat(pairMatches.stream().map(m -> m.getHomeTeam().getId()).collect(Collectors.toSet())).hasSize(2);
        });
    }

    @Test
    void schedule_noTeamPlaysItself() {
        assertThat(scheduler.schedule(league, teams(3), LocalDate.now()))
                .allMatch(m -> !m.getHomeTeam().getId().equals(m.getAwayTeam().getId()));
    }

    @Test
    void schedule_allMatchesBelongToLeague() {
        assertThat(scheduler.schedule(league, teams(2), LocalDate.now()))
                .allMatch(m -> m.getLeague().getId().equals(1L));
    }

    @Test
    void schedule_eachTeamPlaysOncePerRound() {
        List<Team> teamList = teams(4);

        Map<LocalDate, List<Match>> byDate = scheduler.schedule(league, teamList, LocalDate.now()).stream()
                .collect(Collectors.groupingBy(m -> m.getMatchDateTime().toLocalDate()));

        byDate.values().forEach(roundMatches -> {
            Set<UUID> used = new HashSet<>();
            for (Match m : roundMatches) {
                assertThat(used).doesNotContain(m.getHomeTeam().getId(), m.getAwayTeam().getId());
                used.add(m.getHomeTeam().getId());
                used.add(m.getAwayTeam().getId());
            }
        });
    }

    @Test
    void schedule_firstRoundStartsOneDayAfterStartDate() {
        LocalDate startDate = LocalDate.of(2025, 1, 1);

        assertThat(scheduler.schedule(league, teams(2), startDate).getFirst().getMatchDateTime())
                .isEqualTo(startDate.plusDays(1).atTime(18, 0).atOffset(ZoneOffset.UTC));
    }

    @Test
    void schedule_allRoundsSpacedByThreeDays() {
        LocalDate startDate = LocalDate.of(2025, 1, 1);

        List<LocalDate> roundDates = scheduler.schedule(league, teams(4), startDate).stream()
                .map(m -> m.getMatchDateTime().toLocalDate())
                .distinct().sorted().toList();

        for (int i = 1; i < roundDates.size(); i++) {
            assertThat(roundDates.get(i)).isEqualTo(roundDates.get(i - 1).plusDays(3));
        }
    }

    @Test
    void schedule_allMatchesAtCorrectTime() {
        assertThat(scheduler.schedule(league, teams(4), LocalDate.of(2025, 1, 1)))
                .allMatch(m -> m.getMatchDateTime().toLocalTime().equals(LocalTime.of(18, 0)));
    }

    @Test
    void schedule_neverProducesNullTeams() {
        assertThat(scheduler.schedule(league, teams(3), LocalDate.now()))
                .allMatch(m -> m.getHomeTeam() != null && m.getAwayTeam() != null);
    }

    @Test
    void schedule_largeEvenTeamCount_returnsCorrectStructure() {
        List<Team> teamList = teams(10);

        List<Match> matches = scheduler.schedule(league, teamList, LocalDate.of(2025, 1, 1));

        assertThat(matches).hasSize(10 * 9);

        Map<LocalDate, List<Match>> byRound = matches.stream()
                .collect(Collectors.groupingBy(m -> m.getMatchDateTime().toLocalDate()));

        assertThat(byRound).hasSize(2 * (teamList.size() - 1));
        byRound.values().forEach(r -> assertThat(r).hasSize(teamList.size() / 2));
    }

    @Test
    void schedule_largeOddTeamCount_returnsCorrectStructure() {
        List<Team> teamList = teams(11);

        List<Match> matches = scheduler.schedule(league, teamList, LocalDate.of(2025, 1, 1));

        assertThat(matches).hasSize(11 * 10);

        int paddedCount = 12;
        Map<LocalDate, List<Match>> byRound = matches.stream()
                .collect(Collectors.groupingBy(m -> m.getMatchDateTime().toLocalDate()));

        assertThat(byRound).hasSize(2 * (paddedCount - 1));
        byRound.values().forEach(r -> assertThat(r).hasSize(paddedCount / 2 - 1));
    }
}
