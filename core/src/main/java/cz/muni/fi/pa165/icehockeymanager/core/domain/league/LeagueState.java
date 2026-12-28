package cz.muni.fi.pa165.icehockeymanager.core.domain.league;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Represents the state of a league")
public enum LeagueState {
    PENDING,
    ACTIVE,
    FINISHED
}
