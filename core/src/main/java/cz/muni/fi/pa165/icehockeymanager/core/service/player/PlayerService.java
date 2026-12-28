package cz.muni.fi.pa165.icehockeymanager.core.service.player;

import cz.muni.fi.pa165.icehockeymanager.core.repository.player.PlayerRepository;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;

    public List<Player> findAll() {
        return playerRepository.findAll();
    }

    public List<Player> findByTeamId(UUID teamId) {
        return playerRepository.findByTeam_Id(teamId);
    }

    public List<Player> findFreeAgents() {
        return playerRepository.findByTeamIsNull();
    }

    public int countByTeamId(UUID teamId) {
        return playerRepository.countByTeam_Id(teamId);
    }

    public void assignToTeam(UUID playerId, Team team) {
        Player player = getPlayerById(playerId);
        player.setTeam(team);
        playerRepository.save(player);
    }

    public void releaseFromTeam(UUID playerId) {
        Player player = getPlayerById(playerId);
        player.setTeam(null);
        playerRepository.save(player);
    }

    public Player createPlayer(String name, String nationality, Position position, int age,
                               int shootingAccuracy, int speed, int endurance,
                               int defensiveAbility, int currentForm, int salary) {

        Player player = Player.builder()
                .name(name)
                .nationality(nationality)
                .position(position)
                .age(age)
                .shootingAccuracy(shootingAccuracy)
                .speed(speed)
                .endurance(endurance)
                .defensiveAbility(defensiveAbility)
                .currentForm(currentForm)
                .salary(salary)
                .build();

        return playerRepository.save(player);
    }

    public Player updatePlayerAttributes(UUID id, Integer shootingAccuracy, Integer speed,
                                         Integer endurance, Integer defensiveAbility,
                                         Integer currentForm, Integer salary) {

        Player player = playerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Player not found"));

        if (shootingAccuracy != null) {
            player.setShootingAccuracy(shootingAccuracy);
        }
        if (speed != null) {
            player.setSpeed(speed);
        }
        if (endurance != null) {
            player.setEndurance(endurance);
        }
        if (defensiveAbility != null) {
            player.setDefensiveAbility(defensiveAbility);
        }
        if (currentForm != null) {
            player.setCurrentForm(currentForm);
        }
        if (salary != null) {
            player.setSalary(salary);
        }

        return playerRepository.save(player);
    }

    public int getPayrollByTeamId(UUID teamId) {
        return playerRepository.findByTeam_Id(teamId).stream()
                .mapToInt(Player::getSalary)
                .sum();
    }

    public void deletePlayer(UUID id) {
        playerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Player not found"));
        playerRepository.deleteById(id);
    }

    public Player getPlayerById(UUID id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Player not found"));
    }

    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    public double calculateOverallRating(UUID playerId) {
        return computeRating(getPlayerById(playerId));
    }

    public List<Player> getTopPlayersByPosition(Position position, int limit) {
        List<Player> candidates = (position != null)
                ? playerRepository.findByPosition(position)
                : playerRepository.findAll();

        return candidates.stream()
                .sorted(Comparator.comparingDouble(this::computeRating).reversed())
                .limit(limit)
                .toList();
    }

    public double computeRating(Player player) {
        return player.computeRating();
    }
}