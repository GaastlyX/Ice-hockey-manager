package cz.muni.fi.pa165.icehockeymanager.history.facade;

import cz.muni.fi.pa165.icehockeymanager.history.dto.TeamMatchRecordDto;
import cz.muni.fi.pa165.icehockeymanager.history.dto.TeamMatchStatsDto;
import cz.muni.fi.pa165.icehockeymanager.history.mappers.TeamMatchRecordMapper;
import cz.muni.fi.pa165.icehockeymanager.history.service.TeamMatchHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TeamMatchHistoryFacade {

    private final TeamMatchHistoryService teamMatchHistoryService;
    private final TeamMatchRecordMapper teamMatchRecordMapper;

    public List<TeamMatchRecordDto> findByTeamId(UUID teamId) {
        return teamMatchHistoryService.findByTeamId(teamId).stream()
                .map(teamMatchRecordMapper::mapToTeamMatchRecordDto)
                .toList();
    }

    public List<TeamMatchRecordDto> findByTeamIdAndOpponent(UUID teamId, UUID opponentId) {
        return teamMatchHistoryService.findByTeamIdAndOpponent(teamId, opponentId).stream()
                .map(teamMatchRecordMapper::mapToTeamMatchRecordDto)
                .toList();
    }

    public List<TeamMatchRecordDto> findByTeamIdAndLeague(UUID teamId, Long leagueId) {
        return teamMatchHistoryService.findByTeamIdAndLeague(teamId, leagueId).stream()
                .map(teamMatchRecordMapper::mapToTeamMatchRecordDto)
                .toList();
    }

    public TeamMatchRecordDto findLatestByTeamId(UUID teamId) {
        return teamMatchRecordMapper.mapToTeamMatchRecordDto(teamMatchHistoryService.findLatestByTeamId(teamId));
    }

    public TeamMatchStatsDto getStats(UUID teamId) {
        return teamMatchRecordMapper.mapToTeamMatchStatsDto(teamId, teamMatchHistoryService.getStats(teamId));
    }

    public TeamMatchStatsDto getStatsByLeague(UUID teamId, Long leagueId) {
        return teamMatchRecordMapper.mapToTeamMatchStatsDto(teamId, teamMatchHistoryService.getStatsByLeague(teamId, leagueId));
    }

    public TeamMatchStatsDto getStatsByOpponent(UUID teamId, UUID opponentId) {
        return teamMatchRecordMapper.mapToTeamMatchStatsDto(teamId, teamMatchHistoryService.getStatsByOpponent(teamId, opponentId));
    }
}
