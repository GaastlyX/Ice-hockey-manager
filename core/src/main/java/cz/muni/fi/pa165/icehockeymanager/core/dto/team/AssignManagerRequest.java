package cz.muni.fi.pa165.icehockeymanager.core.dto.team;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(description = "Request payload for registering the authenticated user as manager of a team")
public record AssignManagerRequest(

        @Schema(description = "Unique identifier of the team to manage", example = "550e8400-e29b-41d4-a716-446655440000")
        @NotNull UUID teamId
) {
}