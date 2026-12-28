package cz.muni.fi.pa165.icehockeymanager.core.dto.league;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Request payload for updating a league")
public record UpdateLeagueRequest(

        @Schema(description = "League name", example = "NHL")
        String name,

        @Schema(description = "Maximum allowed salary cap", example = "5000000")
        Integer salaryCap,

        @Schema(description = "Minimum roster size", example = "18")
        Integer minRosterSize,

        @Schema(description = "Maximum roster size", example = "25")
        Integer maxRosterSize,

        @Schema(description = "Transfer window start", example = "2026-01-01")
        LocalDate transferWindowStart,

        @Schema(description = "Transfer window end", example = "2026-02-01")
        LocalDate transferWindowEnd

) {}