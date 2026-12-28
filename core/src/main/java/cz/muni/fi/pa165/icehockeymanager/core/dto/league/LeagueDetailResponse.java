package cz.muni.fi.pa165.icehockeymanager.core.dto.league;


import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Detailed representation of a league")
public record LeagueDetailResponse(

        @Schema(description = "Unique identifier of the league", example = "1")
        Long id,

        @Schema(description = "League name", example = "Czech Extraliga")
        String name,

        @Schema(description = "Maximum total salary cap for teams in this league", example = "82500000")
        Integer salaryCap,

        @Schema(description = "Minimum number of players required on a team roster", example = "18")
        Integer minRosterSize,

        @Schema(description = "Maximum number of players allowed on a team roster", example = "25")
        Integer maxRosterSize,

        @Schema(description = "Start date of the transfer window", example = "2026-01-01")
        LocalDate transferWindowStart,

        @Schema(description = "End date of the transfer window", example = "2026-02-01")
        LocalDate transferWindowEnd,

        @Schema(description = "Current state of the league: PENDING, ACTIVE, or FINISHED", example = "PENDING")
        String state
) {}
