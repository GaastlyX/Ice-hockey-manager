package cz.muni.fi.pa165.icehockeymanager.core.dto.team;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Hockey team with budget and current league enrollment")
public record TeamDto(
        @Schema(
                description = "Unique identifier of the team",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID id,

        @Schema(
                description = "Name of the team",
                example = "Boston Bruins"
        )
        String name,

        @Schema(
                description = "ID of the assigned team manager",
                example = "550e8400-e29b-41d4-a716-446655440001"
        )
        UUID managerId,

        @Schema(
                description = "ID of the league this team is currently enrolled in"
        )
        Long leagueId,

        @Schema(description = "Available team budget")
        long budget
) {
}
