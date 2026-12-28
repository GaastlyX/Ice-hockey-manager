package cz.muni.fi.pa165.icehockeymanager.core.facade.league;


import cz.muni.fi.pa165.icehockeymanager.core.domain.league.LeagueSettings;
import cz.muni.fi.pa165.icehockeymanager.core.dto.league.*;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.TeamDto;
import cz.muni.fi.pa165.icehockeymanager.core.mappers.league.LeagueMapper;
import cz.muni.fi.pa165.icehockeymanager.core.mappers.team.TeamMapper;
import cz.muni.fi.pa165.icehockeymanager.core.service.league.LeagueService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LeagueFacade {

    private final LeagueService leagueService;
    private final LeagueMapper leagueMapper;
    private final TeamMapper teamMapper;

    @Transactional
    public LeagueDetailResponse createLeague(CreateLeagueRequest request) {
        LeagueSettingsDto s = request.settings();
        LeagueSettings settings = new LeagueSettings(
                s.salaryCap(), s.minRosterSize(), s.maxRosterSize(),
                s.transferWindowStart(), s.transferWindowEnd()
        );
        return leagueMapper.mapToDto(leagueService.createLeague(request.name(), settings));
    }

    @Transactional(readOnly = true)
    public LeagueDetailResponse getLeagueById(Long id) {
        return leagueMapper.mapToDto(
                leagueService.getLeagueById(id)
        );
    }

    @Transactional(readOnly = true)
    public LeagueDetailResponse getLatestLeague() {
        return leagueMapper.mapToDto(
                leagueService.getLatestLeague()
        );
    }

    @Transactional(readOnly = true)
    public List<LeagueStandingDto> getStandings(Long leagueId) {
        return leagueService.getStandings(leagueId);
    }

    @Transactional
    public LeagueDetailResponse startLeague() {
        return leagueMapper.mapToDto(
                leagueService.startLeague()
        );
    }

    @Transactional
    public LeagueDetailResponse updateLeague(Long leagueId, UpdateLeagueRequest request) {
        LeagueSettings patch = new LeagueSettings(
                request.salaryCap(), request.minRosterSize(), request.maxRosterSize(),
                request.transferWindowStart(), request.transferWindowEnd()
        );
        return leagueMapper.mapToDto(leagueService.updateLeague(leagueId, request.name(), patch));
    }

    @Transactional
    public TeamDto enrollTeam(Long leagueId, UUID teamId) {
        return teamMapper.mapToDto(leagueService.enrollTeam(leagueId, teamId));
    }

    @Transactional
    public LeagueDetailResponse finishLeague() {
        return leagueMapper.mapToDto(leagueService.finishLeague());
    }
}
