package cz.muni.fi.pa165.icehockeymanager.history.mappers;

import cz.muni.fi.pa165.icehockeymanager.history.domain.TeamMatchRecord;
import cz.muni.fi.pa165.icehockeymanager.history.dto.TeamMatchRecordDto;
import cz.muni.fi.pa165.icehockeymanager.history.dto.TeamMatchStatsDto;
import cz.muni.fi.pa165.icehockeymanager.history.repository.TeamMatchStatsAggregate;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface TeamMatchRecordMapper {

    TeamMatchRecordDto mapToTeamMatchRecordDto(TeamMatchRecord teamMatchRecord);

    default TeamMatchStatsDto mapToTeamMatchStatsDto(UUID teamId, TeamMatchStatsAggregate raw) {
        double winRate = raw.totalMatches() == 0 ? 0.0 : (double) raw.wins() / raw.totalMatches();
        return new TeamMatchStatsDto(
                teamId,
                raw.totalMatches(), raw.wins(), raw.losses(), raw.draws(),
                raw.goalsScored(), raw.goalsConceded(),
                raw.goalsScored() - raw.goalsConceded(),
                winRate
        );
    }
}
