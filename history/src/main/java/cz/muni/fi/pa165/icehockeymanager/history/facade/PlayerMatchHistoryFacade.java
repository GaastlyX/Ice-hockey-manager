package cz.muni.fi.pa165.icehockeymanager.history.facade;

import cz.muni.fi.pa165.icehockeymanager.history.domain.PlayerMatchRecord;
import cz.muni.fi.pa165.icehockeymanager.history.dto.PlayerMatchRecordDto;
import cz.muni.fi.pa165.icehockeymanager.history.service.PlayerMatchHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlayerMatchHistoryFacade {

    private final PlayerMatchHistoryService service;

    public List<PlayerMatchRecordDto> findByPlayerId(UUID playerId) {
        return service.findByPlayerId(playerId).stream().map(this::toDto).toList();
    }

    public List<PlayerMatchRecordDto> findByMatchId(UUID matchId) {
        return service.findByMatchId(matchId).stream().map(this::toDto).toList();
    }

    private PlayerMatchRecordDto toDto(PlayerMatchRecord r) {
        return new PlayerMatchRecordDto(r.getId(), r.getPlayerId(), r.getTeamId(), r.getMatchId(), r.getGoals(), r.getAssists(), r.getPlayedAt());
    }
}