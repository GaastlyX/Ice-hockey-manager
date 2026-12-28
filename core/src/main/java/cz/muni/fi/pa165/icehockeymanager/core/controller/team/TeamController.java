package cz.muni.fi.pa165.icehockeymanager.core.controller.team;

import cz.muni.fi.pa165.icehockeymanager.common.exception.ErrorResponse;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.PlayerDto;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.*;
import cz.muni.fi.pa165.icehockeymanager.core.facade.team.TeamFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/teams")
@Tag(name = "Teams", description = "Manage hockey teams and their rosters")
public class TeamController {

    private final TeamFacade teamFacade;

    public TeamController(TeamFacade teamFacade) {
        this.teamFacade = teamFacade;
    }

    @Operation(summary = "Get all teams")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of all teams",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = TeamDto.class))))
    })
    @GetMapping
    public List<TeamDto> getAllTeams() {
        return teamFacade.getAllTeams();
    }

    @Operation(summary = "Create a new team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Team created",
                    content = @Content(schema = @Schema(implementation = TeamDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TeamDto createTeam(@Valid @RequestBody CreateTeamRequest request) {
        return teamFacade.createTeam(request);
    }

    @Operation(summary = "Update a team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Team updated",
                    content = @Content(schema = @Schema(implementation = TeamDto.class))),
            @ApiResponse(responseCode = "404", description = "Team not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public TeamDto updateTeam(
            @Parameter(description = "Team ID", required = true)
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTeamRequest request
    ) {
        return teamFacade.updateTeam(id, request);
    }

    @Operation(summary = "Register the authenticated user as manager of a team",
            description = "Assigns the currently logged-in user as the manager of the specified team. " +
                    "The manager ID is taken from the JWT — no managerId field in the request body. " +
                    "Fails if the team already has a manager or if the caller is already managing another team.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Registered as manager",
                    content = @Content(schema = @Schema(implementation = TeamDto.class))),
            @ApiResponse(responseCode = "404", description = "Team not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Team already has a manager, or caller is already managing a team",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PatchMapping("/manager")
    public TeamDto registerAsManager(
            @Valid @RequestBody AssignManagerRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID managerId = UUID.fromString(jwt.getClaimAsString("userId"));
        return teamFacade.assignManager(request.teamId(), managerId);
    }

    @Operation(summary = "Add a player to a team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Player added to the team",
                    content = @Content(schema = @Schema(implementation = TeamDto.class))),
            @ApiResponse(responseCode = "404", description = "Team or player not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Roster or budget constraint violated",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/players/add")
    public TeamDto addPlayer(@Valid @RequestBody AddPlayerRequest request) {
        return teamFacade.addPlayer(request);
    }

    @Operation(summary = "Remove a player from a team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Player removed from the team",
                    content = @Content(schema = @Schema(implementation = TeamDto.class))),
            @ApiResponse(responseCode = "404", description = "Team or player not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/players/remove")
    public TeamDto removePlayer(@Valid @RequestBody RemovePlayerRequest request) {
        return teamFacade.removePlayer(request);
    }

    @Operation(summary = "Get all free agent players")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of free agents",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = PlayerDto.class))))
    })
    @GetMapping("/free-agents")
    public List<PlayerDto> getFreeAgents() {
        return teamFacade.getFreeAgents();
    }

    @Operation(summary = "Get players by team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of players in the team",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = PlayerDto.class)))),
            @ApiResponse(responseCode = "404", description = "Team not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{teamId}/players")
    public List<PlayerDto> getPlayersByTeam(
            @Parameter(description = "Team ID", required = true)
            @PathVariable UUID teamId) {
        return teamFacade.getPlayersByTeam(teamId);
    }

    @Operation(summary = "Get team by manager ID (admin only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Team found, or empty body if no team is assigned to this manager")
    })
    @GetMapping("/manager/{managerId}")
    public Optional<TeamDto> getTeamByManager(
            @Parameter(description = "Manager user ID", required = true)
            @PathVariable UUID managerId) {
        return teamFacade.getTeamByManager(managerId);
    }

    @Operation(summary = "Get the authenticated manager's own team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Team found, or empty body if not assigned to any team")
    })
    @GetMapping("/my-team")
    public Optional<TeamDto> getMyTeam(@AuthenticationPrincipal Jwt jwt) {
        UUID managerId = UUID.fromString(jwt.getClaimAsString("userId"));
        return teamFacade.getTeamByManager(managerId);
    }

}