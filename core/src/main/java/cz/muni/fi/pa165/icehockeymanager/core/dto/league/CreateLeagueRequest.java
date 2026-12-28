package cz.muni.fi.pa165.icehockeymanager.core.dto.league;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request payload for creating a new hockey league")
public record CreateLeagueRequest(

        @Schema(description = "Name of the league", example = "Czech Extraliga")
        @NotBlank
        String name,

        @Schema(description = "League settings")
        @NotNull
        @Valid
        LeagueSettingsDto settings

) {}