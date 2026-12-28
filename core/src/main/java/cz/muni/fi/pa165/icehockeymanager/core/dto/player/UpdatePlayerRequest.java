package cz.muni.fi.pa165.icehockeymanager.core.dto.player;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Schema(description = "Request payload for updating a player's skill attributes")
public record UpdatePlayerRequest(
        @Min(value = 1, message = "Shooting accuracy must be between 1 and 100")
        @Max(value = 100, message = "Shooting accuracy must be between 1 and 100")
        @Schema(description = "Updated shooting accuracy (1–100)")
        Integer shootingAccuracy,

        @Min(value = 1, message = "Speed must be between 1 and 100")
        @Max(value = 100, message = "Speed must be between 1 and 100")
        @Schema(description = "Updated speed (1–100)")
        Integer speed,

        @Min(value = 1, message = "Endurance must be between 1 and 100")
        @Max(value = 100, message = "Endurance must be between 1 and 100")
        @Schema(description = "Updated endurance (1–100)")
        Integer endurance,

        @Min(value = 1, message = "Defensive ability must be between 1 and 100")
        @Max(value = 100, message = "Defensive ability must be between 1 and 100")
        @Schema(description = "Updated defensive ability (1–100)")
        Integer defensiveAbility,

        @Min(value = 1, message = "Current form must be between 1 and 100")
        @Max(value = 100, message = "Current form must be between 1 and 100")
        @Schema(description = "Updated current form (1–100)")
        Integer currentForm,

        @Min(value = 0, message = "Salary must be non-negative")
        @Schema(description = "Updated annual salary")
        Integer salary
) {
}
