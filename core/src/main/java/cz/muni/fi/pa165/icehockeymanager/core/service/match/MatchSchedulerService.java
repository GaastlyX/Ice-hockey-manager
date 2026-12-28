package cz.muni.fi.pa165.icehockeymanager.core.service.match;

import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.Match;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/**
 * Generates a double round-robin schedule using the circle method.
 *
 * <p>Each team plays every other team twice (home and away). Rounds are
 * played every {@value #ROUND_INTERVAL_DAYS} days, starting
 * {@value #FIRST_ROUND_OFFSET_DAYS} day(s) after the league start date.</p>
 *
 * <p>If the number of teams is odd, a bye slot is added so the algorithm
 * always works with an even count; bye matches are silently skipped.</p>
 */
@Component
public class MatchSchedulerService {
    private static final int MATCH_HOUR = 18;
    private static final int MATCH_MINUTE = 0;
    private static final int ROUND_INTERVAL_DAYS = 3;
    private static final int FIRST_ROUND_OFFSET_DAYS = 1;

    /**
     * Generates a round-robin schedule for a given league.
     *
     * @param league    the league entity
     * @param teamList  list of participating teams
     * @param startDate base date of the league; the first round is scheduled
     *                  {@value #FIRST_ROUND_OFFSET_DAYS} day(s) after this date
     * @return list of generated matches
     */
    public List<Match> schedule(League league, List<Team> teamList, LocalDate startDate) {
        List<Team> teams = addByeIfOdd(teamList);
        int teamCount = teams.size();
        int rounds = teamCount - 1;
        List<Match> matches = new ArrayList<>();

        for (int round = 0; round < rounds; round++) {
            OffsetDateTime firstHalf = roundDateTime(startDate, round);
            OffsetDateTime secondHalf = roundDateTime(startDate, round + rounds);

            for (int pairIndex = 0; pairIndex < teamCount / 2; pairIndex++) {
                int homeIndex = (round + pairIndex) % rounds;
                int awayIndex = pairIndex == 0 ? rounds : (rounds - pairIndex + round) % rounds;

                Team home = teams.get(homeIndex);
                Team away = teams.get(awayIndex);

                if (home == null || away == null) continue;

                matches.add(createMatch(league, home, away, firstHalf));
                matches.add(createMatch(league, away, home, secondHalf));
            }
        }

        return matches;
    }

    private List<Team> addByeIfOdd(List<Team> teamList) {
        List<Team> teams = new ArrayList<>(teamList);
        if (teams.size() % 2 != 0) teams.add(null);
        return teams;
    }

    private OffsetDateTime roundDateTime(LocalDate startDate, int roundIndex) {
        return startDate
                .plusDays((long) roundIndex * ROUND_INTERVAL_DAYS + FIRST_ROUND_OFFSET_DAYS)
                .atTime(MATCH_HOUR, MATCH_MINUTE)
                .atOffset(ZoneOffset.UTC);
    }

    private Match createMatch(League league, Team home, Team away, OffsetDateTime dateTime) {
        return Match.builder()
                .league(league)
                .homeTeam(home)
                .awayTeam(away)
                .matchDateTime(dateTime)
                .build();
    }
}

