package cz.muni.fi.pa165.icehockeymanager.core.dto.team;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request payload for updating a hockey team")
public record UpdateTeamRequest(

        @Schema(description = "Name of the team", example = "Boston Bruins")
        @NotBlank
        String name,

        @Schema(description = "Team budget", example = "5000000")
        Long budget
) {}
