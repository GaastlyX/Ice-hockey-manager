package cz.muni.fi.pa165.icehockeymanager.common.event;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record MatchResultEvent(
        List<UUID> recipientIds,
        UUID matchId,
        Long leagueId,
        UUID homeTeamId,
        UUID awayTeamId,
        String homeTeamName,
        String awayTeamName,
        int homeScore,
        int awayScore,
        OffsetDateTime playedAt
) implements Serializable {

}
