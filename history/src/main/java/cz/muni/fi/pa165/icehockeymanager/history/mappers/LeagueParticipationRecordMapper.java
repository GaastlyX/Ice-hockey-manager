package cz.muni.fi.pa165.icehockeymanager.history.mappers;

import cz.muni.fi.pa165.icehockeymanager.history.domain.LeagueParticipationRecord;
import cz.muni.fi.pa165.icehockeymanager.history.dto.LeagueParticipationRecordDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LeagueParticipationRecordMapper {

    LeagueParticipationRecordDto mapToDto(LeagueParticipationRecord record);
}
