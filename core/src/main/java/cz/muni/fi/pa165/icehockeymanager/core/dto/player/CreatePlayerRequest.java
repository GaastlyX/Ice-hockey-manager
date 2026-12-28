package cz.muni.fi.pa165.icehockeymanager.core.dto.player;

import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Request payload for creating a new hockey player")
public record CreatePlayerRequest(
        @NotBlank(message = "Name must not be blank")
        @Schema(description = "Full name of the player", example = "Dominik Hašek")
        String name,

        @NotBlank(message = "Nationality must not be blank")
        @Schema(description = "Nationality of the player", example = "Czech")
        String nationality,

        @NotNull(message = "Position must not be null")
        @Schema(description = "Player position on the ice")
        Position position,

        @Min(value = 16, message = "Age must be at least 16")
        @Max(value = 50, message = "Age must be at most 50")
        @Schema(description = "Age of the player", example = "25")
        int age,

        @Min(value = 1, message = "Shooting accuracy must be between 1 and 100")
        @Max(value = 100, message = "Shooting accuracy must be between 1 and 100")
        @Schema(description = "Shooting accuracy (1–100)", example = "80")
        int shootingAccuracy,

        @Min(value = 1, message = "Speed must be between 1 and 100")
        @Max(value = 100, message = "Speed must be between 1 and 100")
        @Schema(description = "Speed (1–100)", example = "75")
        int speed,

        @Min(value = 1, message = "Endurance must be between 1 and 100")
        @Max(value = 100, message = "Endurance must be between 1 and 100")
        @Schema(description = "Endurance (1–100)", example = "70")
        int endurance,

        @Min(value = 1, message = "Defensive ability must be between 1 and 100")
        @Max(value = 100, message = "Defensive ability must be between 1 and 100")
        @Schema(description = "Defensive ability (1–100)", example = "65")
        int defensiveAbility,

        @Min(value = 1, message = "Current form must be between 1 and 100")
        @Max(value = 100, message = "Current form must be between 1 and 100")
        @Schema(description = "Current form (1–100)", example = "88")
        int currentForm,

        @Min(value = 0, message = "Salary must be non-negative")
        @Schema(description = "Annual salary", example = "500000")
        int salary
) {
}
