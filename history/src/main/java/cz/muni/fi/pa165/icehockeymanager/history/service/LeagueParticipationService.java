package cz.muni.fi.pa165.icehockeymanager.history.service;

import cz.muni.fi.pa165.icehockeymanager.history.repository.LeagueParticipationRepository;
import cz.muni.fi.pa165.icehockeymanager.history.domain.LeagueParticipationRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeagueParticipationService {

    private final LeagueParticipationRepository repository;

    @Transactional
    public void recordParticipations(Long leagueId, List<UUID> teamIds, OffsetDateTime finishedAt) {
        teamIds.forEach(teamId ->
                repository.save(LeagueParticipationRecord.builder()
                        .teamId(teamId)
                        .leagueId(leagueId)
                        .finishedAt(finishedAt)
                        .build())
        );
    }

    @Transactional(readOnly = true)
    public List<LeagueParticipationRecord> findByTeam(UUID teamId) {
        return repository.findByTeamId(teamId);
    }

    @Transactional(readOnly = true)
    public List<LeagueParticipationRecord> findByLeague(Long leagueId) {
        return repository.findByLeagueId(leagueId);
    }
}
