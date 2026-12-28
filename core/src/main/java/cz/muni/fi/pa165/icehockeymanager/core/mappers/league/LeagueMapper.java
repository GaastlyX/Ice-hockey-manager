package cz.muni.fi.pa165.icehockeymanager.core.mappers.league;


import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.dto.league.LeagueDetailResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LeagueMapper {

    @Mapping(target = "salaryCap", source = "settings.salaryCap")
    @Mapping(target = "minRosterSize", source = "settings.minRosterSize")
    @Mapping(target = "maxRosterSize", source = "settings.maxRosterSize")
    @Mapping(target = "transferWindowStart", source = "settings.transferWindowStart")
    @Mapping(target = "transferWindowEnd", source = "settings.transferWindowEnd")
    @Mapping(target = "state", expression = "java(league.getLeagueState().name())")
    LeagueDetailResponse mapToDto(League league);
}