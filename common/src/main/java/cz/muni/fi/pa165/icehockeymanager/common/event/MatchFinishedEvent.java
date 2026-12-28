package cz.muni.fi.pa165.icehockeymanager.common.event;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record MatchFinishedEvent(
        UUID matchId,
        UUID homeTeamId,
        UUID awayTeamId,
        Long leagueId,
        int homeScore,
        int awayScore,
        OffsetDateTime playedAt,
        List<PlayerStatLine> playerStats
) implements Serializable {

}
