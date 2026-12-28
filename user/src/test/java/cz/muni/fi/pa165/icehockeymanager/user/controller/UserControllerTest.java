package cz.muni.fi.pa165.icehockeymanager.user.controller;

import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.GlobalExceptionHandler;
import tools.jackson.databind.ObjectMapper;
import cz.muni.fi.pa165.icehockeymanager.user.dto.RegisterUserRequest;
import cz.muni.fi.pa165.icehockeymanager.user.dto.UpdateUserRequest;
import cz.muni.fi.pa165.icehockeymanager.user.dto.UserDto;
import cz.muni.fi.pa165.icehockeymanager.user.facade.UserFacade;
import cz.muni.fi.pa165.icehockeymanager.user.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserRestController.class)
@Import({GlobalExceptionHandler.class, UserControllerTest.TestSecurityConfig.class})
class UserControllerTest {

    @TestConfiguration
    @EnableWebSecurity
    static class TestSecurityConfig {
        @Bean
        public SecurityFilterChain testFilterChain(HttpSecurity http, JwtDecoder jwtDecoder) throws Exception {
            http
                    .csrf(AbstractHttpConfigurer::disable)
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers(HttpMethod.POST, "/api/users/register").permitAll()
                            .requestMatchers("/api/users/**").hasRole("ADMIN")
                            .anyRequest().authenticated()
                    )
                    .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {
                        jwt.decoder(jwtDecoder);
                        jwt.jwtAuthenticationConverter(jwtAuthenticationConverter());
                    }));
            return http.build();
        }

        @Bean
        public JwtAuthenticationConverter jwtAuthenticationConverter() {
            JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
            converter.setJwtGrantedAuthoritiesConverter(jwt -> {
                String role = jwt.getClaimAsString("role");
                if (role == null) return List.of();
                return List.<GrantedAuthority>of(new SimpleGrantedAuthority("ROLE_" + role));
            });
            return converter;
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserFacade userFacade;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void update_validInput_returnsUpdatedUser() throws Exception {
        UUID id = UUID.randomUUID();
        UpdateUserRequest request = TestDataFactory.updateUserRequest;
        UserDto dto = TestDataFactory.userDto;

        Mockito.when(userFacade.update(id, request)).thenReturn(dto);

        mockMvc.perform(put("/api/users/{id}", id)
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dto.id().toString()));
    }

    @Test
    void update_invalidInput_returnsBadRequest() throws Exception {
        mockMvc.perform(put("/api/users/{id}", UUID.randomUUID())
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateUserRequest(null, null))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findById_userFound_returnsUser() throws Exception {
        UUID id = UUID.randomUUID();
        UserDto dto = TestDataFactory.userDto;

        Mockito.when(userFacade.findById(id)).thenReturn(dto);

        mockMvc.perform(get("/api/users/{id}", id)
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dto.id().toString()));
    }

    @Test
    void findAll_usersExist_returnsList() throws Exception {
        List<UserDto> list = List.of(TestDataFactory.userDto, TestDataFactory.userDto);
        Mockito.when(userFacade.findAll()).thenReturn(list);

        mockMvc.perform(get("/api/users")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void findAll_noUsers_returnsEmptyList() throws Exception {
        Mockito.when(userFacade.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/users")
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void delete_validId_returnsNoContent() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.doNothing().when(userFacade).delete(id);

        mockMvc.perform(delete("/api/users/{id}", id)
                        .with(jwt().jwt(t -> t.claim("role", "ADMIN")).authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNoContent());
    }

    @Test
    void register_validInput_returnsCreatedUser() throws Exception {
        RegisterUserRequest request = TestDataFactory.registerUserRequest;
        UserDto dto = TestDataFactory.userDto;

        Mockito.when(userFacade.register(request)).thenReturn(dto);

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(dto.username()));
    }

    @Test
    void register_noAuthentication_isPublicEndpoint() throws Exception {
        RegisterUserRequest request = TestDataFactory.registerUserRequest;
        Mockito.when(userFacade.register(request)).thenReturn(TestDataFactory.userDto);

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void register_blankUsername_returnsBadRequest() throws Exception {
        RegisterUserRequest request = new RegisterUserRequest("", "s3cr3t!", "new@example.com");

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_shortPassword_returnsBadRequest() throws Exception {
        RegisterUserRequest request = new RegisterUserRequest("new_manager", "abc", "new@example.com");

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_invalidEmail_returnsBadRequest() throws Exception {
        RegisterUserRequest request = new RegisterUserRequest("new_manager", "s3cr3t!", "not-an-email");

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_duplicateUsername_returnsBadRequest() throws Exception {
        RegisterUserRequest request = TestDataFactory.registerUserRequest;
        Mockito.when(userFacade.register(request)).thenThrow(new BadRequestException("Username is already taken"));

        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
