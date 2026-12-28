package cz.muni.fi.pa165.icehockeymanager.common.event;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record TransferCompletedEvent(
        List<UUID> recipientIds,
        Long leagueId,
        UUID teamId,
        UUID playerId,
        String playerName,
        String teamName,
        OffsetDateTime occurredAt
) implements Serializable {

}
