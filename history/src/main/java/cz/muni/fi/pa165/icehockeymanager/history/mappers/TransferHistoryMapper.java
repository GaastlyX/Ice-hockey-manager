package cz.muni.fi.pa165.icehockeymanager.history.mappers;

import cz.muni.fi.pa165.icehockeymanager.history.domain.TransferHistory;
import cz.muni.fi.pa165.icehockeymanager.history.dto.TransferHistoryDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TransferHistoryMapper {

    TransferHistoryDto mapToTransferHistoryDto(TransferHistory transferHistory);
}
