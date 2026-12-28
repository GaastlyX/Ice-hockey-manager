package cz.muni.fi.pa165.icehockeymanager.core.dto.team;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request payload for creating a new hockey team")
public record CreateTeamRequest(

        @Schema(description = "Name of the Team", example = "Boston Bruins")
        @NotBlank
        String name,

        @Schema(description = "Initial team budget", example = "5000000")
        long initialBudget

) {}