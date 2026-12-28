package cz.muni.fi.pa165.icehockeymanager.history.repository;

import cz.muni.fi.pa165.icehockeymanager.history.domain.PlayerMatchRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PlayerMatchHistoryRepository extends JpaRepository<PlayerMatchRecord, UUID> {
    List<PlayerMatchRecord> findByPlayerIdOrderByPlayedAtDesc(UUID playerId);
    List<PlayerMatchRecord> findByMatchId(UUID matchId);
}