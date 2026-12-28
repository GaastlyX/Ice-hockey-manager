package cz.muni.fi.pa165.icehockeymanager.core.mappers.match;

import cz.muni.fi.pa165.icehockeymanager.core.domain.match.Match;
import cz.muni.fi.pa165.icehockeymanager.core.dto.match.MatchDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MatchMapper {

    @Mapping(target = "homeTeamId", expression = "java(match.getHomeTeam().getId())")
    @Mapping(target = "awayTeamId", expression = "java(match.getAwayTeam().getId())")
    @Mapping(target = "leagueId", expression = "java(match.getLeague().getId())")
    MatchDto mapToDto(Match match);
}
