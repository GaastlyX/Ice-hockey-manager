package cz.muni.fi.pa165.icehockeymanager.history.integration;

import cz.muni.fi.pa165.icehockeymanager.history.repository.TransferHistoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "springdoc.api-docs.enabled=false",
        "springdoc.swagger-ui.enabled=false",
        "springdoc.enable-default-api-docs=false"
})
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
class CreateTransferHistoryIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private TransferHistoryRepository transferHistoryRepository;

    @Test
    void getAllTransfers_shouldReturnEmptyList() throws Exception {
        mockMvc.perform(get("/api/history/transfers")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getTransferById_whenNotExists_shouldReturn404() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(get("/api/history/transfers/{id}", id)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

}
