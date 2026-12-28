package cz.muni.fi.pa165.icehockeymanager.core.mappers.player;

import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.dto.player.PlayerDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PlayerMapper {

    @Mapping(target = "overallRating", expression = "java(mapOverallRating(player))")
    PlayerDto mapToDto(Player player);

    List<PlayerDto> mapToDtoList(List<Player> players);

    default double mapOverallRating(Player player) {
        return player.computeRating();
    }
}
