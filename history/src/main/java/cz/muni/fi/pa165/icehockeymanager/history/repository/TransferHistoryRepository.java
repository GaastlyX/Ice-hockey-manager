package cz.muni.fi.pa165.icehockeymanager.history.repository;

import cz.muni.fi.pa165.icehockeymanager.history.domain.TransferHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TransferHistoryRepository extends JpaRepository<TransferHistory, UUID> {

    List<TransferHistory> findByPlayerId(UUID playerId);

    List<TransferHistory> findByFromTeamId(UUID fromTeamId);

    List<TransferHistory> findByToTeamId(UUID toTeamId);
}
