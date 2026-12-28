package cz.muni.fi.pa165.icehockeymanager.core.facade.team;

import cz.muni.fi.pa165.icehockeymanager.core.dto.player.PlayerDto;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.*;
import cz.muni.fi.pa165.icehockeymanager.core.mappers.player.PlayerMapper;
import cz.muni.fi.pa165.icehockeymanager.core.mappers.team.TeamMapper;
import cz.muni.fi.pa165.icehockeymanager.core.service.team.TeamService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TeamFacade {

    private final TeamService teamService;
    private final PlayerMapper playerMapper;
    private final TeamMapper teamMapper;

    @Transactional
    public TeamDto addPlayer(AddPlayerRequest request) {
        return teamMapper.mapToDto(
                teamService.addPlayer(request.teamId(), request.playerId())
        );
    }

    @Transactional
    public TeamDto removePlayer(RemovePlayerRequest request) {
        return teamMapper.mapToDto(
                teamService.removePlayer(request.teamId(), request.playerId())
        );
    }

    @Transactional
    public TeamDto createTeam(CreateTeamRequest request) {
        return teamMapper.mapToDto(
                teamService.createTeam(request.name(), request.initialBudget())
        );
    }

    @Transactional
    public TeamDto updateTeam(UUID id, UpdateTeamRequest request) {
        return teamMapper.mapToDto(
                teamService.updateTeam(id, request.name(), request.budget())
        );
    }

    public TeamDto assignManager(UUID teamId, UUID managerId) {
        return teamMapper.mapToDto(
                teamService.assignManager(teamId, managerId)
        );
    }

    @Transactional(readOnly = true)
    public List<PlayerDto> getPlayersByTeam(UUID teamId) {
        return playerMapper.mapToDtoList(teamService.getPlayersByTeam(teamId));
    }

    @Transactional(readOnly = true)
    public List<PlayerDto> getFreeAgents() {
        return playerMapper.mapToDtoList(teamService.getFreeAgents());
    }

    @Transactional(readOnly = true)
    public Optional<TeamDto> getTeamByManager(UUID managerId) {
        return teamService.getTeamByManagerId(managerId).map(teamMapper::mapToDto);
    }

    @Transactional(readOnly = true)
    public List<TeamDto> getAllTeams() {
        return teamMapper.mapToDtoList(teamService.getAllTeams());
    }

    @Transactional(readOnly = true)
    public TeamDto getTeamById(UUID teamId) {
        return teamMapper.mapToDto(teamService.getTeamById(teamId));
    }
}
