package cz.muni.fi.pa165.icehockeymanager.user.facade;

import cz.muni.fi.pa165.icehockeymanager.user.domain.User;
import cz.muni.fi.pa165.icehockeymanager.user.dto.UpdateUserRequest;
import cz.muni.fi.pa165.icehockeymanager.user.dto.UserDto;
import cz.muni.fi.pa165.icehockeymanager.user.mappers.UserMapper;
import cz.muni.fi.pa165.icehockeymanager.user.service.UserService;
import cz.muni.fi.pa165.icehockeymanager.user.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class UserFacadeTest {

    @Mock
    private UserService userService;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserFacade userFacade;

    @Test
    void update_validInput_returnsUserDto() {
        UUID id = UUID.randomUUID();
        UpdateUserRequest request = TestDataFactory.updateUserRequest;
        User entity = TestDataFactory.userEntity;
        UserDto dto = TestDataFactory.userDto;

        Mockito.when(userMapper.mapToUserEntity(request)).thenReturn(entity);
        Mockito.when(userService.update(id, entity)).thenReturn(entity);
        Mockito.when(userMapper.mapToDto(entity)).thenReturn(dto);

        assertThat(userFacade.update(id, request)).isEqualTo(dto);
    }

    @Test
    void findById_userFound_returnsUserDto() {
        UUID id = UUID.randomUUID();
        User entity = TestDataFactory.userEntity;
        UserDto dto = TestDataFactory.userDto;

        Mockito.when(userService.findById(id)).thenReturn(entity);
        Mockito.when(userMapper.mapToDto(entity)).thenReturn(dto);

        assertThat(userFacade.findById(id)).isEqualTo(dto);
    }

    @Test
    void findAll_usersExist_returnsDtoList() {
        List<User> entities = List.of(TestDataFactory.userEntity);
        List<UserDto> dtos = List.of(TestDataFactory.userDto);

        Mockito.when(userService.findAll()).thenReturn(entities);
        Mockito.when(userMapper.mapToDtoList(entities)).thenReturn(dtos);

        assertThat(userFacade.findAll()).isEqualTo(dtos);
    }

    @Test
    void findAll_noUsers_returnsEmptyList() {
        Mockito.when(userService.findAll()).thenReturn(List.of());
        Mockito.when(userMapper.mapToDtoList(List.of())).thenReturn(List.of());

        assertThat(userFacade.findAll()).isEmpty();
    }

    @Test
    void delete_validId_callsService() {
        UUID id = UUID.randomUUID();
        Mockito.doNothing().when(userService).delete(id);

        userFacade.delete(id);

        Mockito.verify(userService).delete(id);
    }
}
