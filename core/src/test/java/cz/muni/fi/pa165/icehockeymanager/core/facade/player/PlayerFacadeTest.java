package cz.muni.fi.pa165.icehockeymanager.core.facade.player;

import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.CreatePlayerRequest;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.PlayerDto;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.UpdatePlayerRequest;
import cz.muni.fi.pa165.icehockeymanager.core.mappers.player.PlayerMapper;
import cz.muni.fi.pa165.icehockeymanager.core.service.player.PlayerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerFacadeTest {

    @Mock
    private PlayerService playerService;

    @Mock
    private PlayerMapper playerMapper;

    private PlayerFacade playerFacade;

    @BeforeEach
    void setUp() {
        playerFacade = new PlayerFacade(playerService, playerMapper);
    }

    @Test
    void createPlayer_shouldCallServiceAndMapToDto() {
        UUID id = UUID.randomUUID();
        CreatePlayerRequest request = new CreatePlayerRequest(
                "Jaromir Jagr", "Czech", Position.FORWARD, 25,
                90, 85, 80, 60, 88, 500_000
        );
        Player player = player(id, "Jaromir Jagr", Position.FORWARD);
        PlayerDto playerDto = playerDto(id, "Jaromir Jagr", Position.FORWARD, 83.55);

        when(playerService.createPlayer("Jaromir Jagr", "Czech", Position.FORWARD, 25,
                90, 85, 80, 60, 88, 500_000)).thenReturn(player);
        when(playerMapper.mapToDto(player)).thenReturn(playerDto);

        PlayerDto result = playerFacade.createPlayer(request);

        verify(playerService).createPlayer("Jaromir Jagr", "Czech", Position.FORWARD, 25,
                90, 85, 80, 60, 88, 500_000);
        assertThat(result.id()).isEqualTo(id);
        assertThat(result.name()).isEqualTo("Jaromir Jagr");
        assertThat(result.position()).isEqualTo(Position.FORWARD);
    }

    @Test
    void updatePlayerAttributes_shouldCallServiceAndMapToDto() {
        UUID id = UUID.randomUUID();
        UpdatePlayerRequest request = new UpdatePlayerRequest(95, null, null, null, null, null);
        Player player = player(id, "Jaromir Jagr", Position.FORWARD);
        player.setShootingAccuracy(95);
        PlayerDto playerDto = playerDto(id, "Jaromir Jagr", Position.FORWARD, 85.3);
        playerDto = new PlayerDto(
                playerDto.id(),
                playerDto.name(),
                playerDto.nationality(),
                playerDto.position(),
                playerDto.age(),
                95,
                playerDto.speed(),
                playerDto.endurance(),
                playerDto.defensiveAbility(),
                playerDto.currentForm(),
                playerDto.salary(),
                playerDto.overallRating()
        );

        when(playerService.updatePlayerAttributes(id, 95, null, null, null, null, null))
                .thenReturn(player);
        when(playerMapper.mapToDto(player)).thenReturn(playerDto);

        PlayerDto result = playerFacade.updatePlayerAttributes(id, request);

        verify(playerService).updatePlayerAttributes(id, 95, null, null, null, null, null);
        assertThat(result.id()).isEqualTo(id);
        assertThat(result.shootingAccuracy()).isEqualTo(95);
    }

    @Test
    void deletePlayer_shouldCallService() {
        UUID id = UUID.randomUUID();

        playerFacade.deletePlayer(id);

        verify(playerService).deletePlayer(id);
    }

    @Test
    void getPlayerById_shouldCallServiceAndMapToDto() {
        UUID id = UUID.randomUUID();
        Player player = player(id, "Dominik Hasek", Position.GOALKEEPER);
        PlayerDto playerDto = playerDto(id, "Dominik Hasek", Position.GOALKEEPER, 77.75);

        when(playerService.getPlayerById(id)).thenReturn(player);
        when(playerMapper.mapToDto(player)).thenReturn(playerDto);

        PlayerDto result = playerFacade.getPlayerById(id);

        verify(playerService).getPlayerById(id);
        assertThat(result.id()).isEqualTo(id);
        assertThat(result.name()).isEqualTo("Dominik Hasek");
    }

    @Test
    void getAllPlayers_shouldCallServiceAndMapToDtoList() {
        Player p1 = player(UUID.randomUUID(), "P1", Position.FORWARD);
        Player p2 = player(UUID.randomUUID(), "P2", Position.DEFENDER);
        List<PlayerDto> playerDtos = List.of(
                playerDto(p1.getId(), "P1", Position.FORWARD, 83.55),
                playerDto(p2.getId(), "P2", Position.DEFENDER, 80.8)
        );

        when(playerService.getAllPlayers()).thenReturn(List.of(p1, p2));
        when(playerMapper.mapToDtoList(List.of(p1, p2))).thenReturn(playerDtos);

        List<PlayerDto> result = playerFacade.getAllPlayers();

        verify(playerService).getAllPlayers();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(p1.getId());
        assertThat(result.get(1).id()).isEqualTo(p2.getId());
    }

    @Test
    void calculateOverallRating_shouldDelegateToService() {
        UUID id = UUID.randomUUID();

        when(playerService.calculateOverallRating(id)).thenReturn(83.8);

        double result = playerFacade.calculateOverallRating(id);

        verify(playerService).calculateOverallRating(id);
        assertThat(result).isEqualTo(83.8);
    }

    @Test
    void getTopPlayersByPosition_shouldCallServiceAndMapToDto() {
        Player player = player(UUID.randomUUID(), "Jagr", Position.FORWARD);
        List<PlayerDto> playerDtos = List.of(playerDto(player.getId(), "Jagr", Position.FORWARD, 83.55));

        when(playerService.getTopPlayersByPosition(Position.FORWARD, 5))
                .thenReturn(List.of(player));
        when(playerMapper.mapToDtoList(List.of(player))).thenReturn(playerDtos);

        List<PlayerDto> result = playerFacade.getTopPlayersByPosition(Position.FORWARD, 5);

        verify(playerService).getTopPlayersByPosition(Position.FORWARD, 5);
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().name()).isEqualTo("Jagr");
    }

    private Player player(UUID id, String name, Position position) {
        return Player.builder()
                .id(id)
                .name(name)
                .nationality("Czech")
                .position(position)
                .age(25)
                .shootingAccuracy(90)
                .speed(85)
                .endurance(80)
                .defensiveAbility(60)
                .currentForm(88)
                .build();
    }

    private PlayerDto playerDto(UUID id, String name, Position position, double overallRating) {
        return new PlayerDto(
                id,
                name,
                "Czech",
                position,
                25,
                90,
                85,
                80,
                60,
                88,
                0,
                overallRating
        );
    }
}
