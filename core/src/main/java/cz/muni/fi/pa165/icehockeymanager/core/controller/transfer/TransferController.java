package cz.muni.fi.pa165.icehockeymanager.core.controller.transfer;

import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.ErrorResponse;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.TeamDto;
import cz.muni.fi.pa165.icehockeymanager.core.dto.transfer.TransferPlayerRequest;
import cz.muni.fi.pa165.icehockeymanager.core.facade.team.TeamFacade;
import cz.muni.fi.pa165.icehockeymanager.core.facade.transfer.TransferFacade;
import io.swagger.v3.oas.annotations.Operation;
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

import java.util.UUID;


@RestController
@RequestMapping("/api/transfers")
@Tag(name = "Transfers", description = "Buy free agents and release players from a team")
public class TransferController {

    private final TransferFacade transferFacade;
    private final TeamFacade teamFacade;

    public TransferController(TransferFacade transferFacade, TeamFacade teamFacade) {
        this.transferFacade = transferFacade;
        this.teamFacade = teamFacade;
    }

    @Operation(
            summary = "Buy a free agent",
            description = "Signs a free-agent player to the specified team, deducting the player's salary from the team budget. " +
                    "Fails if the transfer window is closed, the budget is insufficient, or the roster is full."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Player signed successfully"),
            @ApiResponse(responseCode = "400", description = "Budget exceeded, roster full, transfer window closed, or caller manages no team",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Active league, team, or player not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/buy-free-agent")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void buyFreeAgent(@Valid @RequestBody TransferPlayerRequest request,
                             @AuthenticationPrincipal Jwt jwt) {
        UUID managerId = UUID.fromString(jwt.getClaimAsString("userId"));
        TeamDto team = teamFacade.getTeamByManager(managerId)
                .orElseThrow(() -> new BadRequestException("You do not manage any team"));
        transferFacade.buyFreeAgent(team.id(), request.playerId());
    }

    @Operation(
            summary = "Release a player",
            description = "Releases a player from the specified team back to the free-agent pool. " +
                    "Fails if the player is not on the team or if the roster minimum would be breached."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Player released successfully"),
            @ApiResponse(responseCode = "400", description = "Player not on the team, minimum roster constraint violated, or caller manages no team",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Active league, team, or player not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/release-player")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void releasePlayer(@Valid @RequestBody TransferPlayerRequest request,
                              @AuthenticationPrincipal Jwt jwt) {
        UUID managerId = UUID.fromString(jwt.getClaimAsString("userId"));
        TeamDto team = teamFacade.getTeamByManager(managerId)
                .orElseThrow(() -> new BadRequestException("You do not manage any team"));
        transferFacade.releasePlayer(team.id(), request.playerId());
    }

}