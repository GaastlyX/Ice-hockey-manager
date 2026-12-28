package cz.muni.fi.pa165.icehockeymanager.core.dto.transfer;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(description = "Request payload for a player transfer (buy free agent or release player)")
public record TransferPlayerRequest(

        @Schema(description = "ID of the player being transferred", example = "0b8c2c63-6c5e-4d5b-8b2e-9e52c63f7f9a")
        @NotNull UUID playerId
) {
}