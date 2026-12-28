package cz.muni.fi.pa165.icehockeymanager.history.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Transfer history response DTO")
public class TransferHistoryDto {

    @Schema(description = "Unique identifier of the transfer record")
    private UUID id;

    @Schema(description = "ID of the player who was transferred")
    private UUID playerId;

    @Schema(description = "ID of the team the player transferred from")
    private UUID fromTeamId;

    @Schema(description = "ID of the team the player transferred to")
    private UUID toTeamId;

    @Schema(description = "Timestamp when the transfer occurred")
    private OffsetDateTime transferredAt;
}
