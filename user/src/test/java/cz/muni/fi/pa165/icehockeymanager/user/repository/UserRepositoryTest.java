package cz.muni.fi.pa165.icehockeymanager.user.repository;

import cz.muni.fi.pa165.icehockeymanager.user.domain.User;
import cz.muni.fi.pa165.icehockeymanager.user.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private void saveUser() {
        User user = new User();
        user.setUsername(TestDataFactory.userEntity.getUsername());
        user.setPassword(TestDataFactory.userEntity.getPassword());
        user.setEmail(TestDataFactory.userEntity.getEmail());
        user.setRole(TestDataFactory.userEntity.getRole());
        userRepository.save(user);
    }

    @Test
    void existsByEmail_existingEmail_returnsTrue() {
        saveUser();

        assertThat(userRepository.existsByEmail(TestDataFactory.userEntity.getEmail())).isTrue();
    }

    @Test
    void existsByEmail_nonExistingEmail_returnsFalse() {
        assertThat(userRepository.existsByEmail("nobody@example.com")).isFalse();
    }

    @Test
    void findByUsername_existingUsername_returnsUser() {
        saveUser();

        var result = userRepository.findByUsername(TestDataFactory.userEntity.getUsername());

        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo(TestDataFactory.userEntity.getEmail());
    }

    @Test
    void findByUsername_nonExistingUsername_returnsEmpty() {
        assertThat(userRepository.findByUsername("unknown_user")).isEmpty();
    }
}
