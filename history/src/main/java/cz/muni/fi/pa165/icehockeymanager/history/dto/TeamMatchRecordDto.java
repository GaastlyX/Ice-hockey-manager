package cz.muni.fi.pa165.icehockeymanager.history.dto;

import cz.muni.fi.pa165.icehockeymanager.history.domain.MatchResult;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.UUID;

@Schema(description = "Team match history record from one team's perspective")
public record TeamMatchRecordDto(

        @Schema(description = "Record ID")
        UUID id,

        @Schema(description = "Team this record belongs to")
        UUID teamId,

        @Schema(description = "Opponent team")
        UUID opponentId,

        @Schema(description = "League in which the match was played")
        Long leagueId,

        @Schema(description = "Original match ID")
        UUID matchId,

        @Schema(description = "Goals scored by this team")
        int goalsScored,

        @Schema(description = "Goals conceded by this team")
        int goalsConceded,

        @Schema(description = "Match result from this team's perspective")
        MatchResult result,

        @Schema(description = "Whether this team was the home side")
        boolean wasHome,

        @Schema(description = "When the match was played")
        OffsetDateTime playedAt,

        @Schema(description = "When this record was stored")
        OffsetDateTime recordedAt
) {}
