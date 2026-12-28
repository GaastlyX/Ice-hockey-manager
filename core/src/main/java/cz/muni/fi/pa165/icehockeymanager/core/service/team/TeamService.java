package cz.muni.fi.pa165.icehockeymanager.core.service.team;

import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.repository.team.TeamRepository;
import cz.muni.fi.pa165.icehockeymanager.core.service.player.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final PlayerService playerService;

    public Team createTeam(String name, long initialBudget) {
        Team team = Team.builder()
                .name(name)
                .budget(initialBudget)
                .build();
        return teamRepository.save(team);
    }

    public void deductBudget(UUID teamId, int amount) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team not found"));
        team.setBudget(team.getBudget() - amount);
        teamRepository.save(team);
    }

    public void refundBudget(UUID teamId, int amount) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team not found"));
        team.setBudget(team.getBudget() + amount);
        teamRepository.save(team);
    }

    public List<Player> getPlayersByTeam(UUID teamId) {
        getTeamById(teamId);
        return playerService.findByTeamId(teamId);
    }

    public List<Player> getFreeAgents() {
        return playerService.findFreeAgents();
    }

    public Team getTeamById(UUID teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team not found"));
    }

    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    public List<Team> getTeamsByLeague(Long leagueId) {
        return teamRepository.findByLeague_Id(leagueId);
    }

    public Optional<Team> getTeamByManagerId(UUID managerId) {
        return teamRepository.findByManagerId(managerId);
    }

    public Team updateTeam(UUID teamId, String name, Long budget) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team not found"));
        team.setName(name);
        if (budget != null) {
            team.setBudget(budget);
        }
        return teamRepository.save(team);
    }

    public Team addPlayer(UUID teamId, UUID playerId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team not found"));

        Player player = playerService.getPlayerById(playerId);

        if (player.getTeam() != null && !player.getTeam().getId().equals(teamId)) {
            throw new BadRequestException("Player already assigned to another team");
        }

        if (player.getTeam() == null) {
            playerService.assignToTeam(playerId, team);
        }

        return team;
    }

    public Team removePlayer(UUID teamId, UUID playerId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team not found"));

        Player player = playerService.getPlayerById(playerId);

        if (player.getTeam() == null || !teamId.equals(player.getTeam().getId())) {
            throw new NotFoundException("Player is not in the team");
        }

        playerService.releaseFromTeam(playerId);

        return team;
    }

    public Team assignManager(UUID teamId, UUID managerId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team not found"));
        if (team.getManagerId() != null) {
            throw new BadRequestException("Team already has a manager");
        }
        if (teamRepository.findByManagerId(managerId).isPresent()) {
            throw new BadRequestException("You are already managing a team");
        }
        team.setManagerId(managerId);
        return teamRepository.save(team);
    }

    public Team enrollInLeague(UUID teamId, League league) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team not found"));
        team.setLeague(league);
        return teamRepository.save(team);
    }

    public void unenrollAllFromLeague(Long leagueId) {
        List<Team> teams = teamRepository.findByLeague_Id(leagueId);
        teams.forEach(t -> t.setLeague(null));
        teamRepository.saveAll(teams);
    }
}