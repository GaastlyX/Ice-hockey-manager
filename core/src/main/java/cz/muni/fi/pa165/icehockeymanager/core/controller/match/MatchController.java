package cz.muni.fi.pa165.icehockeymanager.core.controller.match;

import cz.muni.fi.pa165.icehockeymanager.core.dto.match.FinishMatchRequest;
import cz.muni.fi.pa165.icehockeymanager.core.dto.match.MatchDto;
import cz.muni.fi.pa165.icehockeymanager.core.facade.match.MatchFacade;
import cz.muni.fi.pa165.icehockeymanager.common.exception.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
@Tag(name = "Matches", description = "Manage hockey matches")
public class MatchController {

    private final MatchFacade matchFacade;

    @Autowired
    public MatchController(MatchFacade matchFacade) {
        this.matchFacade = matchFacade;
    }


    @Operation(summary = "Get all matches by league")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "List of matches",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = MatchDto.class)))),
            @ApiResponse(responseCode = "404", description = "League not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/league/{leagueId}")
    public List<MatchDto> findAllByLeague(
            @Parameter(description = "League ID", required = true)
            @PathVariable Long leagueId
    ) {
        return matchFacade.findAllByLeague(leagueId);
    }

    @Operation(summary = "Finish a match with explicit scores")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Match finished",
                    content = @Content(schema = @Schema(implementation = MatchDto.class))),
            @ApiResponse(responseCode = "400", description = "Match already played or invalid input",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Match not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/{id}/finish")
    @ResponseStatus(HttpStatus.OK)
    public MatchDto finishMatch(
            @Parameter(description = "Match ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody FinishMatchRequest request
    ) {
        return matchFacade.finishMatch(id, request);
    }

    @Operation(summary = "Simulate a match result based on player attributes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Match simulated",
                    content = @Content(schema = @Schema(implementation = MatchDto.class))),
            @ApiResponse(responseCode = "400", description = "Match already played",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Match not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/{id}/simulate")
    @ResponseStatus(HttpStatus.OK)
    public MatchDto simulateMatch(
            @Parameter(description = "Match ID", required = true) @PathVariable UUID id
    ) {
        return matchFacade.simulateMatch(id);
    }

}
