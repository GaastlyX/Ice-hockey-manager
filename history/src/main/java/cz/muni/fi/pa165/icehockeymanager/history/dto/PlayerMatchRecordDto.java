package cz.muni.fi.pa165.icehockeymanager.history.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PlayerMatchRecordDto(
        UUID id,
        UUID playerId,
        UUID teamId,
        UUID matchId,
        int goals,
        int assists,
        OffsetDateTime playedAt
) {}