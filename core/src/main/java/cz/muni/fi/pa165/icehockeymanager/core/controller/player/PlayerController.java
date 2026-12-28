package cz.muni.fi.pa165.icehockeymanager.core.controller.player;

import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.CreatePlayerRequest;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.PlayerDto;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.UpdatePlayerRequest;
import cz.muni.fi.pa165.icehockeymanager.core.facade.player.PlayerFacade;
import cz.muni.fi.pa165.icehockeymanager.common.exception.ErrorResponse;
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
@RequestMapping("/api/players")
@Tag(name = "Players", description = "Manage hockey players and their skill attributes")
public class PlayerController {

    private final PlayerFacade playerFacade;

    public PlayerController(PlayerFacade playerFacade) {
        this.playerFacade = playerFacade;
    }

    @Operation(summary = "Create a new player")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Player created",
                    content = @Content(schema = @Schema(implementation = PlayerDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlayerDto addFreeAgent(@Valid @RequestBody CreatePlayerRequest request) {
        return playerFacade.createPlayer(request);
    }

    @Operation(summary = "Update a player's skill attributes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Player updated",
                    content = @Content(schema = @Schema(implementation = PlayerDto.class))),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public PlayerDto updatePlayer(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePlayerRequest request
    ) {
        return playerFacade.updatePlayerAttributes(id, request);
    }

    @Operation(summary = "Delete a player")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Player deleted"),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePlayer(@PathVariable UUID id) {
        playerFacade.deletePlayer(id);
    }

    @Operation(summary = "Get player by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Player found",
                    content = @Content(schema = @Schema(implementation = PlayerDto.class))),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public PlayerDto getPlayerById(@PathVariable UUID id) {
        return playerFacade.getPlayerById(id);
    }

    @Operation(summary = "Get all players")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of players",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = PlayerDto.class))))
    })
    @GetMapping
    public List<PlayerDto> getAllPlayers() {
        return playerFacade.getAllPlayers();
    }


    @Operation(
            summary = "Get position-weighted overall rating for a player",
            description = "Weights vary by position: goalkeepers prioritise defensive ability, "
                    + "forwards prioritise shooting accuracy."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rating calculated"),
            @ApiResponse(responseCode = "404", description = "Player not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}/rating")
    public double getOverallRating(@PathVariable UUID id) {
        return playerFacade.calculateOverallRating(id);
    }

    @Operation(
            summary = "Get top players by overall rating",
            description = "Returns the best players sorted by position-weighted rating. "
                    + "Optionally filter by position."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of top players",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = PlayerDto.class))))
    })
    @GetMapping("/top")
    public List<PlayerDto> getTopPlayersByPosition(
            @Parameter(description = "Filter by position (optional)")
            @RequestParam(required = false) Position position,
            @Parameter(description = "Maximum number of results (default 10)")
            @RequestParam(defaultValue = "10") int limit
    ) {
        return playerFacade.getTopPlayersByPosition(position, limit);
    }
}
