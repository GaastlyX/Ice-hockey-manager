package cz.muni.fi.pa165.icehockeymanager.history.repository;

import cz.muni.fi.pa165.icehockeymanager.history.domain.LeagueParticipationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LeagueParticipationRepository extends JpaRepository<LeagueParticipationRecord, UUID> {

    List<LeagueParticipationRecord> findByTeamId(UUID teamId);

    List<LeagueParticipationRecord> findByLeagueId(Long leagueId);
}
