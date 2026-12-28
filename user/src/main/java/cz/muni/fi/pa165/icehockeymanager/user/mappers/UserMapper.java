package cz.muni.fi.pa165.icehockeymanager.user.mappers;

import cz.muni.fi.pa165.icehockeymanager.user.domain.User;
import cz.muni.fi.pa165.icehockeymanager.user.dto.RegisterUserRequest;
import cz.muni.fi.pa165.icehockeymanager.user.dto.UpdateUserRequest;
import cz.muni.fi.pa165.icehockeymanager.user.dto.UserDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "username", ignore = true)
    @Mapping(target = "password", ignore = true)
    User mapToUserEntity(UpdateUserRequest dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    User mapToUserEntity(RegisterUserRequest dto);

    UserDto mapToDto(User user);

    List<UserDto> mapToDtoList(List<User> users);
}
