package cz.muni.fi.pa165.icehockeymanager.user.util;

import cz.muni.fi.pa165.icehockeymanager.user.domain.User;
import cz.muni.fi.pa165.icehockeymanager.user.domain.UserRole;
import cz.muni.fi.pa165.icehockeymanager.user.dto.RegisterUserRequest;
import cz.muni.fi.pa165.icehockeymanager.user.dto.UpdateUserRequest;
import cz.muni.fi.pa165.icehockeymanager.user.dto.UserDto;

import java.util.UUID;

public class TestDataFactory {

    public static User userEntity = getUserEntityFactory();
    public static UserDto userDto = getUserDtoFactory();
    public static UpdateUserRequest updateUserRequest = getUpdateUserRequestFactory();
    public static RegisterUserRequest registerUserRequest = getRegisterUserRequestFactory();

    private static RegisterUserRequest getRegisterUserRequestFactory() {
        return new RegisterUserRequest("new_manager", "s3cr3t!", "new@example.com");
    }

    private static User getUserEntityFactory() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("test_manager");
        user.setPassword("$2a$10$wqU7uYbHeJk9yFudFx.q4e9lZpTBfax6EIk2cAXcVYW2j.3dnXatS");
        user.setEmail("john@example.com");
        user.setRole(UserRole.MANAGER);
        return user;
    }

    private static UserDto getUserDtoFactory() {
        return new UserDto(
                UUID.randomUUID(),
                "test_manager",
                "john@example.com",
                UserRole.MANAGER
        );
    }

    private static UpdateUserRequest getUpdateUserRequestFactory() {
        return new UpdateUserRequest(
                "new@example.com",
                UserRole.ADMIN
        );
    }
}
