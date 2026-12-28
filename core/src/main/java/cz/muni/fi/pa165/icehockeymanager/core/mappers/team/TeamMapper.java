package cz.muni.fi.pa165.icehockeymanager.core.mappers.team;

import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.dto.team.TeamDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TeamMapper {

    @Mapping(target = "leagueId", expression = "java(team.getLeague() != null ? team.getLeague().getId() : null)")
    TeamDto mapToDto(Team team);

    List<TeamDto> mapToDtoList(List<Team> teams);
}
