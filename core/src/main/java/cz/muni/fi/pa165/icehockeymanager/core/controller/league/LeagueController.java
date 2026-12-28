package cz.muni.fi.pa165.icehockeymanager.core.controller.league;

import cz.muni.fi.pa165.icehockeymanager.common.exception.ErrorResponse;
import cz.muni.fi.pa165.icehockeymanager.core.dto.league.*;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.TeamDto;
import cz.muni.fi.pa165.icehockeymanager.core.facade.league.LeagueFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/leagues")
@Tag(name = "Leagues", description = "Manage hockey leagues, standings, and team enrollment")
public class LeagueController {

    private final LeagueFacade leagueFacade;

    public LeagueController(LeagueFacade leagueFacade) {
        this.leagueFacade = leagueFacade;
    }

    @Operation(summary = "Create a new league")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "League created",
                    content = @Content(schema = @Schema(implementation = LeagueDetailResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeagueDetailResponse createLeague(@Valid @RequestBody CreateLeagueRequest request) {
        return leagueFacade.createLeague(request);
    }

    @Operation(summary = "Get the most recently created league")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "League found",
                    content = @Content(schema = @Schema(implementation = LeagueDetailResponse.class))),
            @ApiResponse(responseCode = "404", description = "No league exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/latest")
    public LeagueDetailResponse getLatestLeague() {
        return leagueFacade.getLatestLeague();
    }

    @Operation(summary = "Get a league by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "League found",
                    content = @Content(schema = @Schema(implementation = LeagueDetailResponse.class))),
            @ApiResponse(responseCode = "404", description = "League not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public LeagueDetailResponse getLeagueBySeason(
            @Parameter(description = "League ID", required = true)
            @PathVariable Long id) {
        return leagueFacade.getLeagueById(id);
    }

    @Operation(
            summary = "Get league standings",
            description = "Computes and returns current standings for the specified league, including points, wins, and rankings."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Standings successfully computed",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = LeagueStandingDto.class)))),
            @ApiResponse(responseCode = "404", description = "League not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "League is pending",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}/standings")
    public List<LeagueStandingDto> getStandings(
            @Parameter(description = "League ID", required = true)
            @PathVariable Long id
    ) {
        return leagueFacade.getStandings(id);
    }

    @Operation(
            summary = "Start league",
            description = "Validates league, generates matches via match service, and transitions league state to STARTED."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "League successfully started",
                    content = @Content(schema = @Schema(implementation = LeagueDetailResponse.class))),
            @ApiResponse(responseCode = "404", description = "League not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid league state or insufficient data",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/start")
    public LeagueDetailResponse startLeague() {
        return leagueFacade.startLeague();
    }

    @Operation(summary = "Update league")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "League updated",
                    content = @Content(schema = @Schema(implementation = LeagueDetailResponse.class))),
            @ApiResponse(responseCode = "404", description = "League not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid update",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PatchMapping("/{id}")
    public LeagueDetailResponse updateLeague(
            @PathVariable Long id,
            @Valid @RequestBody UpdateLeagueRequest request
    ) {
        return leagueFacade.updateLeague(id, request);
    }

    @Operation(summary = "Enroll a team in the league")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Team enrolled",
                    content = @Content(schema = @Schema(implementation = TeamDto.class))),
            @ApiResponse(responseCode = "404", description = "League or team not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "League is not in PENDING state or team already enrolled",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/{leagueId}/teams/{teamId}")
    public TeamDto enrollTeam(
            @PathVariable Long leagueId,
            @PathVariable UUID teamId
    ) {
        return leagueFacade.enrollTeam(leagueId, teamId);
    }

    @Operation(summary = "Finish the active league", description = "Transitions the active league to FINISHED state, clears team enrollments, and records participation history.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "League finished",
                    content = @Content(schema = @Schema(implementation = LeagueDetailResponse.class))),
            @ApiResponse(responseCode = "400", description = "No active league found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/finish")
    public LeagueDetailResponse finishLeague() {
        return leagueFacade.finishLeague();
    }
}
