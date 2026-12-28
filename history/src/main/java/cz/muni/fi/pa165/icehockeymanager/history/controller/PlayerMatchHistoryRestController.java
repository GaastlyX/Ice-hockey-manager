package cz.muni.fi.pa165.icehockeymanager.history.controller;

import cz.muni.fi.pa165.icehockeymanager.history.dto.PlayerMatchRecordDto;
import cz.muni.fi.pa165.icehockeymanager.history.facade.PlayerMatchHistoryFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/history")
@Tag(name = "Player Match History", description = "Query per-player match statistics")
@RequiredArgsConstructor
public class PlayerMatchHistoryRestController {

    private final PlayerMatchHistoryFacade facade;

    @Operation(summary = "Get all match records for a player")
    @GetMapping("/players/{playerId}/matches")
    public List<PlayerMatchRecordDto> getByPlayer(@PathVariable UUID playerId) {
        return facade.findByPlayerId(playerId);
    }

    @Operation(summary = "Get all player stat lines for a match")
    @GetMapping("/matches/{matchId}/players")
    public List<PlayerMatchRecordDto> getByMatch(@PathVariable UUID matchId) {
        return facade.findByMatchId(matchId);
    }
}