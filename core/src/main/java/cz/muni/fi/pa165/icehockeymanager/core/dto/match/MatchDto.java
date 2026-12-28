package cz.muni.fi.pa165.icehockeymanager.core.dto.match;

import cz.muni.fi.pa165.icehockeymanager.core.domain.match.MatchEndingType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.UUID;

@Schema(description = "Scheduled or completed match between two teams")
public record MatchDto(

        @Schema(description = "Unique match ID")
        UUID id,

        @Schema(description = "ID of the home team")
        UUID homeTeamId,

        @Schema(description = "ID of the away team")
        UUID awayTeamId,

        @Schema(description = "Goals scored by the home team; null if the match has not been played yet", example = "3")
        Integer homeTeamScore,

        @Schema(description = "Goals scored by the away team; null if the match has not been played yet", example = "2")
        Integer awayTeamScore,

        @Schema(description = "Scheduled date and time of the match")
        OffsetDateTime matchDateTime,

        @Schema(description = "ID of the league this match belongs to")
        Long leagueId,

        @Schema(description = "How the match ended (REGULAR, OVERTIME, or SHOOTOUT); null if not yet played")
        MatchEndingType matchEndingType
) {
}