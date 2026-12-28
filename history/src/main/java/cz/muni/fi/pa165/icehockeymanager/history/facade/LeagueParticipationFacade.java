package cz.muni.fi.pa165.icehockeymanager.history.facade;

import cz.muni.fi.pa165.icehockeymanager.history.dto.LeagueParticipationRecordDto;
import cz.muni.fi.pa165.icehockeymanager.history.mappers.LeagueParticipationRecordMapper;
import cz.muni.fi.pa165.icehockeymanager.history.service.LeagueParticipationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeagueParticipationFacade {

    private final LeagueParticipationService leagueParticipationService;
    private final LeagueParticipationRecordMapper leagueParticipationRecordMapper;

    public List<LeagueParticipationRecordDto> findByLeague(Long leagueId) {
        return leagueParticipationService.findByLeague(leagueId).stream()
                .map(leagueParticipationRecordMapper::mapToDto)
                .toList();
    }

    public List<LeagueParticipationRecordDto> findByTeam(UUID teamId) {
        return leagueParticipationService.findByTeam(teamId).stream()
                .map(leagueParticipationRecordMapper::mapToDto)
                .toList();
    }
}
