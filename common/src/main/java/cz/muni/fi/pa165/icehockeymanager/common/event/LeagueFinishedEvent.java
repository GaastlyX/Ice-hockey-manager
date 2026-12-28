package cz.muni.fi.pa165.icehockeymanager.common.event;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record LeagueFinishedEvent(
        Long leagueId,
        List<UUID> teamIds,
        OffsetDateTime finishedAt
) implements Serializable {

}
