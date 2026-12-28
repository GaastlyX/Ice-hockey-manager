package cz.muni.fi.pa165.icehockeymanager.user.integration;

import tools.jackson.databind.ObjectMapper;
import cz.muni.fi.pa165.icehockeymanager.user.domain.User;
import cz.muni.fi.pa165.icehockeymanager.user.domain.UserRole;
import cz.muni.fi.pa165.icehockeymanager.user.dto.UpdateUserRequest;
import cz.muni.fi.pa165.icehockeymanager.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "springdoc.api-docs.enabled=false",
        "springdoc.swagger-ui.enabled=false",
        "springdoc.enable-default-api-docs=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserRestControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void update_existingUser_updatesDatabase() throws Exception {
        User user = savedUser("upd_user", "upd@example.com");
        UpdateUserRequest request = new UpdateUserRequest("updated@example.com", UserRole.ADMIN);

        mockMvc.perform(put("/api/users/{id}", user.getId())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("updated@example.com"));

        User updated = userRepository.findById(user.getId()).orElseThrow();
        assertThat(updated.getEmail()).isEqualTo("updated@example.com");
        assertThat(updated.getRole()).isEqualTo(UserRole.ADMIN);
    }

    @Test
    void update_nonExisting_returns404() throws Exception {
        mockMvc.perform(put("/api/users/{id}", UUID.randomUUID())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateUserRequest("x@x.com", UserRole.ADMIN))))
                .andExpect(status().isNotFound());
    }

    @Test
    void findById_existingUser_returnsCorrectData() throws Exception {
        User user = savedUser("find_user", "find@example.com");

        mockMvc.perform(get("/api/users/{id}", user.getId())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId().toString()));
    }

    @Test
    void findById_nonExisting_returns404() throws Exception {
        mockMvc.perform(get("/api/users/{id}", UUID.randomUUID())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void findAll_returnsAllUsers() throws Exception {
        savedUser("user_a", "a@example.com");
        savedUser("user_b", "b@example.com");

        mockMvc.perform(get("/api/users")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void delete_existingUser_removesFromDatabase() throws Exception {
        User user = savedUser("del_user", "del@example.com");

        mockMvc.perform(delete("/api/users/{id}", user.getId())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNoContent());

        assertThat(userRepository.existsById(user.getId())).isFalse();
    }

    @Test
    void delete_nonExisting_returns404() throws Exception {
        mockMvc.perform(delete("/api/users/{id}", UUID.randomUUID())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNotFound());
    }

    private User savedUser(String username, String email) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("$2a$10$wqU7uYbHeJk9yFudFx.q4e9lZpTBfax6EIk2cAXcVYW2j.3dnXatS");
        user.setEmail(email);
        user.setRole(UserRole.MANAGER);
        return userRepository.save(user);
    }
}
