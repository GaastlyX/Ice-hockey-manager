package cz.muni.fi.pa165.icehockeymanager.core.dto.match;

import cz.muni.fi.pa165.icehockeymanager.core.domain.match.MatchEndingType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request payload for manually finishing a match with explicit scores")
public record FinishMatchRequest(

        @Schema(description = "Goals scored by the home team", example = "3")
        @Min(0) int homeScore,

        @Schema(description = "Goals scored by the away team", example = "2")
        @Min(0) int awayScore,

        @Schema(description = "How the match ended: REGULAR, OVERTIME, or SHOOTOUT")
        @NotNull MatchEndingType endingType
) {}