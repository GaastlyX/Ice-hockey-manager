package cz.muni.fi.pa165.icehockeymanager.core.dto.league;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;


@Schema(description = "Represents the standing of a team within a league")
public record LeagueStandingDto(

        @Schema(
                description = "Unique identifier of the team",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID teamId,

        @Schema(
                description = "Name of the team",
                example = "Boston Bruins"
        )
        String teamName,

        @Schema(
                description = "Position in the standings (1 = first place)",
                example = "1"
        )
        int position,

        @Schema(
                description = "Number of games won by the team",
                example = "12"
        )
        int wins,

        @Schema(
                description = "Number of games lost by the team",
                example = "5"
        )
        int losses,

        @Schema(
                description = "Total points accumulated by the team (2 per win)",
                example = "24"
        )
        int points,

        @Schema(
                description = "Total number of goals scored by the team",
                example = "48"
        )
        int goalsScored,

        @Schema(
                description = "Total number of goals conceded by the team",
                example = "30"
        )
        int goalsConceded
) {}
