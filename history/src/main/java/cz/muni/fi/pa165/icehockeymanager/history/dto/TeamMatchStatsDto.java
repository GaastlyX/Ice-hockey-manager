package cz.muni.fi.pa165.icehockeymanager.history.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Aggregated match statistics for a team")
public record TeamMatchStatsDto(

        @Schema(description = "Team ID")
        UUID teamId,

        @Schema(description = "Total matches played")
        long totalMatches,

        @Schema(description = "Total wins")
        long wins,

        @Schema(description = "Total losses")
        long losses,

        @Schema(description = "Total draws")
        long draws,

        @Schema(description = "Total goals scored")
        long goalsScored,

        @Schema(description = "Total goals conceded")
        long goalsConceded,

        @Schema(description = "Goal difference (scored minus conceded)")
        long goalDifference,

        @Schema(description = "Win rate as a value between 0.0 and 1.0")
        double winRate
) {}
