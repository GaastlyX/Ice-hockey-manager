package cz.muni.fi.pa165.icehockeymanager.user.service;

import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.user.domain.User;
import cz.muni.fi.pa165.icehockeymanager.user.repository.UserRepository;
import cz.muni.fi.pa165.icehockeymanager.user.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void findById_userFound_returnsUser() {
        UUID id = TestDataFactory.userEntity.getId();
        Mockito.when(userRepository.findById(id)).thenReturn(Optional.of(TestDataFactory.userEntity));

        User result = userService.findById(id);

        assertThat(result).isEqualTo(TestDataFactory.userEntity);
    }

    @Test
    void findById_userNotFound_throwsNotFoundException() {
        UUID id = UUID.randomUUID();
        Mockito.when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findById(id))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("User with id");
    }

    @Test
    void findAll_usersExist_returnsList() {
        List<User> users = List.of(TestDataFactory.userEntity);
        Mockito.when(userRepository.findAll()).thenReturn(users);

        assertThat(userService.findAll()).isEqualTo(users);
    }

    @Test
    void findAll_noUsers_returnsEmptyList() {
        Mockito.when(userRepository.findAll()).thenReturn(List.of());

        assertThat(userService.findAll()).isEmpty();
    }

    @Test
    void update_validUser_updatesAndSaves() {
        User existing = TestDataFactory.userEntity;
        UUID id = existing.getId();
        User updated = new User();
        updated.setEmail("new@example.com");
        updated.setRole(existing.getRole());

        Mockito.when(userRepository.findById(id)).thenReturn(Optional.of(existing));
        Mockito.when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        Mockito.when(userRepository.save(existing)).thenReturn(existing);

        assertThat(userService.update(id, updated).getEmail()).isEqualTo("new@example.com");
    }

    @Test
    void update_userNotFound_throwsNotFoundException() {
        UUID id = UUID.randomUUID();
        Mockito.when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.update(id, TestDataFactory.userEntity))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_duplicateEmail_throwsBadRequestException() {
        User existing = TestDataFactory.userEntity;
        UUID id = existing.getId();
        User updated = new User();
        updated.setEmail("taken@example.com");

        Mockito.when(userRepository.findById(id)).thenReturn(Optional.of(existing));
        Mockito.when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.update(id, updated))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already registered");
    }

    @Test
    void delete_userExists_callsDelete() {
        UUID id = TestDataFactory.userEntity.getId();
        Mockito.when(userRepository.existsById(id)).thenReturn(true);

        userService.delete(id);

        Mockito.verify(userRepository).deleteById(id);
    }

    @Test
    void delete_userNotFound_throwsNotFoundException() {
        UUID id = UUID.randomUUID();
        Mockito.when(userRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> userService.delete(id))
                .isInstanceOf(NotFoundException.class);
    }
}
