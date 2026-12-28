package cz.muni.fi.pa165.icehockeymanager.history.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request DTO for creating a transfer history record")
public class CreateTransferHistoryRequest {

    @NotNull(message = "Player ID is required")
    @Schema(description = "ID of the player who was transferred", required = true)
    private UUID playerId;

    @Schema(description = "ID of the team the player transferred from")
    private UUID fromTeamId;

    @Schema(description = "ID of the team the player transferred to")
    private UUID toTeamId;
}