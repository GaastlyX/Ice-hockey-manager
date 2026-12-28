package cz.muni.fi.pa165.icehockeymanager.core.dto.team;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(description = "Request payload for adding a player to a team")
public record AddPlayerRequest(

        @Schema(
                description = "Unique identifier of the team",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        @NotNull
        UUID teamId,

        @Schema(
                description = "Unique identifier of the player to be added",
                example = "0b8c2c63-6c5e-4d5b-8b2e-9e52c63f7f9a"
        )
        @NotNull
        UUID playerId

) {}