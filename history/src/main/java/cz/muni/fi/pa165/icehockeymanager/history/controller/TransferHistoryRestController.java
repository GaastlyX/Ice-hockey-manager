package cz.muni.fi.pa165.icehockeymanager.history.controller;

import cz.muni.fi.pa165.icehockeymanager.common.exception.ErrorResponse;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.history.dto.TransferHistoryDto;
import cz.muni.fi.pa165.icehockeymanager.history.facade.TransferHistoryFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/history/transfers")
@Tag(name = "Transfer History", description = "Query player transfer history")
public class TransferHistoryRestController {

    private final TransferHistoryFacade transferHistoryFacade;

    public TransferHistoryRestController(TransferHistoryFacade transferHistoryFacade) {
        this.transferHistoryFacade = transferHistoryFacade;
    }

    @Operation(summary = "Get all transfer records")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "All transfer records retrieved",
                    content = @Content(schema = @Schema(implementation = TransferHistoryDto.class)))
    })
    @GetMapping
    public List<TransferHistoryDto> getAllTransfers() {
        return transferHistoryFacade.findAll();
    }

    @Operation(summary = "Get a transfer by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transfer found",
                    content = @Content(schema = @Schema(implementation = TransferHistoryDto.class))),
            @ApiResponse(responseCode = "404", description = "Transfer not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public TransferHistoryDto getTransferById(@PathVariable UUID id) {
        TransferHistoryDto result = transferHistoryFacade.findById(id);
        if (result == null) {
            throw new NotFoundException(
                    "Transfer not found with id: " + id);
        }
        return result;
    }

    @Operation(summary = "Get all transfers for a player")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transfers for player retrieved",
                    content = @Content(schema = @Schema(implementation = TransferHistoryDto.class)))
    })
    @GetMapping("/player/{playerId}")
    public List<TransferHistoryDto> getTransfersByPlayerId(@PathVariable UUID playerId) {
        return transferHistoryFacade.findByPlayerId(playerId);
    }

    @Operation(summary = "Get all transfers for a team")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transfers for team retrieved",
                    content = @Content(schema = @Schema(implementation = TransferHistoryDto.class)))
    })
    @GetMapping("/team/{teamId}")
    public List<TransferHistoryDto> getTransfersByTeamId(@PathVariable UUID teamId) {
        return transferHistoryFacade.findByTeamId(teamId);
    }

}

