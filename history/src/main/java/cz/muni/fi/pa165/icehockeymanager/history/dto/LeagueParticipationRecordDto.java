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
@Schema(description = "League participation history response DTO")
public class LeagueParticipationRecordDto {

    @Schema(description = "Unique identifier of the participation record")
    private UUID id;

    @Schema(description = "ID of the team that participated")
    private UUID teamId;

    @Schema(description = "ID of the league")
    private Long leagueId;

    @Schema(description = "Timestamp when the league finished")
    private OffsetDateTime finishedAt;

    @Schema(description = "Timestamp when this record was created")
    private OffsetDateTime recordedAt;
}
