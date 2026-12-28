package cz.muni.fi.pa165.icehockeymanager.history.service;

import cz.muni.fi.pa165.icehockeymanager.common.event.PlayerStatLine;
import cz.muni.fi.pa165.icehockeymanager.history.domain.PlayerMatchRecord;
import cz.muni.fi.pa165.icehockeymanager.history.repository.PlayerMatchHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlayerMatchHistoryService {

    private final PlayerMatchHistoryRepository repository;

    @Transactional
    public void recordPlayerStats(UUID matchId, OffsetDateTime playedAt, List<PlayerStatLine> stats) {
        for (PlayerStatLine stat : stats) {
            repository.save(PlayerMatchRecord.builder()
                    .playerId(stat.playerId())
                    .teamId(stat.teamId())
                    .matchId(matchId)
                    .goals(stat.goals())
                    .assists(stat.assists())
                    .playedAt(playedAt)
                    .build());
        }
    }

    @Transactional(readOnly = true)
    public List<PlayerMatchRecord> findByPlayerId(UUID playerId) {
        return repository.findByPlayerIdOrderByPlayedAtDesc(playerId);
    }

    @Transactional(readOnly = true)
    public List<PlayerMatchRecord> findByMatchId(UUID matchId) {
        return repository.findByMatchId(matchId);
    }
}