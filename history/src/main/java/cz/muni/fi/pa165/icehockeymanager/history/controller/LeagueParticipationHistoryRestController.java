package cz.muni.fi.pa165.icehockeymanager.history.controller;

import cz.muni.fi.pa165.icehockeymanager.history.dto.LeagueParticipationRecordDto;
import cz.muni.fi.pa165.icehockeymanager.history.facade.LeagueParticipationFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/history/leagues")
@Tag(name = "League Participation History", description = "Historical records of team participation in leagues")
@RequiredArgsConstructor
public class LeagueParticipationHistoryRestController {

    private final LeagueParticipationFacade leagueParticipationFacade;

    @Operation(summary = "Get all teams that participated in a league")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Participation records retrieved",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = LeagueParticipationRecordDto.class))))
    })
    @GetMapping("/{leagueId}/teams")
    public List<LeagueParticipationRecordDto> getTeamsByLeague(
            @Parameter(description = "League ID", required = true)
            @PathVariable Long leagueId) {
        return leagueParticipationFacade.findByLeague(leagueId);
    }

    @Operation(summary = "Get all leagues a team has participated in")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "League participation records retrieved",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = LeagueParticipationRecordDto.class))))
    })
    @GetMapping("/teams/{teamId}")
    public List<LeagueParticipationRecordDto> getLeaguesByTeam(
            @Parameter(description = "Team ID", required = true)
            @PathVariable UUID teamId) {
        return leagueParticipationFacade.findByTeam(teamId);
    }
}
