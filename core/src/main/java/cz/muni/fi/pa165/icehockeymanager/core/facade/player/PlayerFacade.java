package cz.muni.fi.pa165.icehockeymanager.core.facade.player;

import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.CreatePlayerRequest;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.PlayerDto;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.UpdatePlayerRequest;
import cz.muni.fi.pa165.icehockeymanager.core.mappers.player.PlayerMapper;
import cz.muni.fi.pa165.icehockeymanager.core.service.player.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PlayerFacade {

    private final PlayerService playerService;
    private final PlayerMapper playerMapper;

    @Transactional
    public PlayerDto createPlayer(CreatePlayerRequest request) {
        return playerMapper.mapToDto(
                playerService.createPlayer(
                        request.name(),
                        request.nationality(),
                        request.position(),
                        request.age(),
                        request.shootingAccuracy(),
                        request.speed(),
                        request.endurance(),
                        request.defensiveAbility(),
                        request.currentForm(),
                        request.salary()
                )
        );
    }

    @Transactional
    public PlayerDto updatePlayerAttributes(UUID id, UpdatePlayerRequest request) {
        return playerMapper.mapToDto(
                playerService.updatePlayerAttributes(
                        id,
                        request.shootingAccuracy(),
                        request.speed(),
                        request.endurance(),
                        request.defensiveAbility(),
                        request.currentForm(),
                        request.salary()
                )
        );
    }

    @Transactional
    public void deletePlayer(UUID id) {
        playerService.deletePlayer(id);
    }

    @Transactional(readOnly = true)
    public PlayerDto getPlayerById(UUID id) {
        return playerMapper.mapToDto(playerService.getPlayerById(id));
    }

    @Transactional(readOnly = true)
    public List<PlayerDto> getAllPlayers() {
        return playerMapper.mapToDtoList(playerService.getAllPlayers());
    }

    @Transactional(readOnly = true)
    public double calculateOverallRating(UUID playerId) {
        return playerService.calculateOverallRating(playerId);
    }

    @Transactional(readOnly = true)
    public List<PlayerDto> getTopPlayersByPosition(Position position, int limit) {
        return playerMapper.mapToDtoList(playerService.getTopPlayersByPosition(position, limit));
    }
}
