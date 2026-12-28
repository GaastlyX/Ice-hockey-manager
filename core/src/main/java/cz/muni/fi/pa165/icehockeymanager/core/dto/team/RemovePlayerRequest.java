package cz.muni.fi.pa165.icehockeymanager.core.dto.team;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;


@Schema(description = "Request payload for removing a player from a team")
public record RemovePlayerRequest(

        @Schema(description = "Unique identifier of the team")
        @NotNull
        UUID teamId,

        @Schema(description = "Unique identifier of the player to be removed")
        @NotNull
        UUID playerId

) {}