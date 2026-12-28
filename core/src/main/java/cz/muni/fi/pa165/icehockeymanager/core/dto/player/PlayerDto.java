package cz.muni.fi.pa165.icehockeymanager.core.dto.player;

import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Hockey player profile with skill attributes and computed overall rating")
public record PlayerDto(

        @Schema(description = "Unique player ID")
        UUID id,

        @Schema(description = "Full name", example = "Dominik Hašek")
        String name,

        @Schema(description = "Nationality", example = "Czech")
        String nationality,

        @Schema(description = "Position on the ice")
        Position position,

        @Schema(description = "Age in years", example = "25")
        int age,

        @Schema(description = "Shooting accuracy (1–100)", example = "90")
        int shootingAccuracy,

        @Schema(description = "Speed (1–100)", example = "85")
        int speed,

        @Schema(description = "Endurance (1–100)", example = "80")
        int endurance,

        @Schema(description = "Defensive ability (1–100)", example = "60")
        int defensiveAbility,

        @Schema(description = "Current form (1–100)", example = "88")
        int currentForm,

        @Schema(description = "Annual salary", example = "500000")
        int salary,

        @Schema(description = "Position-weighted overall rating (computed)", example = "83.8")
        double overallRating
) {}
