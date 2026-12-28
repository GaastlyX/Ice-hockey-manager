package cz.muni.fi.pa165.icehockeymanager.history.controller;

import cz.muni.fi.pa165.icehockeymanager.common.exception.ErrorResponse;
import cz.muni.fi.pa165.icehockeymanager.history.dto.TeamMatchRecordDto;
import cz.muni.fi.pa165.icehockeymanager.history.dto.TeamMatchStatsDto;
import cz.muni.fi.pa165.icehockeymanager.history.facade.TeamMatchHistoryFacade;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/history/teams")
@Tag(name = "Team Analytics", description = "Analytical database of team match results and statistics")
@RequiredArgsConstructor
public class TeamMatchHistoryRestController {

    private final TeamMatchHistoryFacade facade;

    @Operation(summary = "Get full match history for a team")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Match history retrieved",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = TeamMatchRecordDto.class))))
    })
    @GetMapping("/{teamId}/matches")
    public List<TeamMatchRecordDto> getTeamHistory(@PathVariable UUID teamId) {
        return facade.findByTeamId(teamId);
    }

    @Operation(summary = "Get the most recent match record for a team")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Latest record retrieved",
                    content = @Content(schema = @Schema(implementation = TeamMatchRecordDto.class))),
            @ApiResponse(responseCode = "404", description = "No history found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{teamId}/matches/latest")
    public TeamMatchRecordDto getLatest(@PathVariable UUID teamId) {
        return facade.findLatestByTeamId(teamId);
    }

    @Operation(summary = "Get match records for a team within a specific league")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "League match records retrieved",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = TeamMatchRecordDto.class))))
    })
    @GetMapping("/{teamId}/matches/league/{leagueId}")
    public List<TeamMatchRecordDto> getMatchesByLeague(
            @PathVariable UUID teamId,
            @PathVariable Long leagueId
    ) {
        return facade.findByTeamIdAndLeague(teamId, leagueId);
    }

    @Operation(summary = "Get head-to-head match records between two teams")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Head-to-head records retrieved",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = TeamMatchRecordDto.class))))
    })
    @GetMapping("/{teamId}/matches/vs/{opponentId}")
    public List<TeamMatchRecordDto> getHeadToHeadMatches(
            @PathVariable UUID teamId,
            @PathVariable UUID opponentId
    ) {
        return facade.findByTeamIdAndOpponent(teamId, opponentId);
    }

    @Operation(summary = "Get overall aggregated stats for a team")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stats retrieved",
                    content = @Content(schema = @Schema(implementation = TeamMatchStatsDto.class)))
    })
    @GetMapping("/{teamId}/stats")
    public TeamMatchStatsDto getStats(@PathVariable UUID teamId) {
        return facade.getStats(teamId);
    }

    @Operation(summary = "Get aggregated stats for a team within a specific league")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "League stats retrieved",
                    content = @Content(schema = @Schema(implementation = TeamMatchStatsDto.class)))
    })
    @GetMapping("/{teamId}/stats/league/{leagueId}")
    public TeamMatchStatsDto getStatsByLeague(
            @PathVariable UUID teamId,
            @PathVariable Long leagueId
    ) {
        return facade.getStatsByLeague(teamId, leagueId);
    }

    @Operation(summary = "Get head-to-head aggregated stats between two teams")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Head-to-head stats retrieved",
                    content = @Content(schema = @Schema(implementation = TeamMatchStatsDto.class)))
    })
    @GetMapping("/{teamId}/stats/vs/{opponentId}")
    public TeamMatchStatsDto getStatsByOpponent(
            @PathVariable UUID teamId,
            @PathVariable UUID opponentId
    ) {
        return facade.getStatsByOpponent(teamId, opponentId);
    }
}
