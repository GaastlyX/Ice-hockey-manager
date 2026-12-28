package cz.muni.fi.pa165.icehockeymanager.core.dto.league;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "League settings defining rules such as salary cap and transfer window")
public record LeagueSettingsDto(

        @Schema(
                description = "Maximum allowed salary cap for teams in the league",
                example = "82500000"
        )
        int salaryCap,

        @Schema(
                description = "Minimum number of players required in a team roster",
                example = "18"
        )
        int minRosterSize,

        @Schema(
                description = "Maximum number of players allowed in a team roster",
                example = "25"
        )
        int maxRosterSize,

        @Schema(
                description = "Start date of the transfer window",
                example = "2026-01-01"
        )
        LocalDate transferWindowStart,

        @Schema(
                description = "End date of the transfer window",
                example = "2026-02-01"
        )
        LocalDate transferWindowEnd
) {}
