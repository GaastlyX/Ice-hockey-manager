package cz.muni.fi.pa165.icehockeymanager.core.util.match;

import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.Match;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.MatchEndingType;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.dto.match.MatchDto;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public class MatchTestDataFactory {

    public static final League LEAGUE = League.builder().id(1L).name("Test League").build();
    public static final Team HOME_TEAM = Team.builder().id(UUID.randomUUID()).name("Home Team").build();
    public static final Team AWAY_TEAM = Team.builder().id(UUID.randomUUID()).name("Away Team").build();
    public static final Team SAME_TEAM = Team.builder().id(UUID.randomUUID()).name("Same Team").build();

    public static Match matchEntity = getMatchEntityFactory();
    public static Match playedMatchEntity = getPlayedMatchEntityFactory();
    public static Match invalidMatchSameTeams = getInvalidMatchSameTeams();
    public static MatchDto matchDto = getMatchDtoFactory();

    private static Match getMatchEntityFactory() {
        Match match = new Match();
        match.setId(UUID.randomUUID());
        match.setHomeTeam(HOME_TEAM);
        match.setAwayTeam(AWAY_TEAM);
        match.setMatchDateTime(OffsetDateTime.now(ZoneOffset.UTC).plusDays(1));
        match.setLeague(LEAGUE);
        return match;
    }

    private static Match getPlayedMatchEntityFactory() {
        Match match = new Match();
        match.setId(UUID.randomUUID());
        match.setHomeTeam(HOME_TEAM);
        match.setAwayTeam(AWAY_TEAM);
        match.setMatchDateTime(OffsetDateTime.now(ZoneOffset.UTC).minusDays(1));
        match.setLeague(LEAGUE);
        match.setHomeTeamScore(2);
        match.setAwayTeamScore(1);
        match.setMatchEndingType(MatchEndingType.REGULAR);
        return match;
    }

    private static Match getInvalidMatchSameTeams() {
        Match match = new Match();
        match.setHomeTeam(SAME_TEAM);
        match.setAwayTeam(SAME_TEAM);
        match.setMatchDateTime(OffsetDateTime.now(ZoneOffset.UTC).plusDays(1));
        match.setLeague(LEAGUE);
        return match;
    }

    private static MatchDto getMatchDtoFactory() {
        return new MatchDto(
                UUID.randomUUID(),
                HOME_TEAM.getId(),
                AWAY_TEAM.getId(),
                null,
                null,
                OffsetDateTime.now(ZoneOffset.UTC).plusDays(1),
                1L,
                null
        );
    }
}
