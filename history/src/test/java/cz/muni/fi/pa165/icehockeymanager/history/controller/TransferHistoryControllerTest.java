package cz.muni.fi.pa165.icehockeymanager.history.controller;

import cz.muni.fi.pa165.icehockeymanager.history.dto.TransferHistoryDto;
import cz.muni.fi.pa165.icehockeymanager.common.exception.GlobalExceptionHandler;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.history.config.SecurityConfig;
import cz.muni.fi.pa165.icehockeymanager.history.facade.TransferHistoryFacade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransferHistoryRestController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class TransferHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransferHistoryFacade transferHistoryFacade;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void getAllTransfers_shouldReturnListOfTransfers() throws Exception {
        UUID id = UUID.randomUUID();
        List<TransferHistoryDto> transfers = List.of(
                new TransferHistoryDto(id, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), OffsetDateTime.now())
        );

        when(transferHistoryFacade.findAll()).thenReturn(transfers);

        mockMvc.perform(get("/api/history/transfers")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()));
    }

    @Test
    void getTransferById_whenExists_shouldReturnTransfer() throws Exception {
        UUID id = UUID.randomUUID();
        TransferHistoryDto transfer = new TransferHistoryDto(
                id, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), OffsetDateTime.now()
        );

        when(transferHistoryFacade.findById(id)).thenReturn(transfer);

        mockMvc.perform(get("/api/history/transfers/{id}", id)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void getTransferById_whenNotExists_shouldReturn404() throws Exception {
        UUID id = UUID.randomUUID();
        when(transferHistoryFacade.findById(id)).thenReturn(null);

        mockMvc.perform(get("/api/history/transfers/{id}", id)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void getTransfersByPlayerId_shouldReturnPlayerTransfers() throws Exception {
        UUID playerId = UUID.randomUUID();
        List<TransferHistoryDto> transfers = List.of(
                new TransferHistoryDto(UUID.randomUUID(), playerId, UUID.randomUUID(), UUID.randomUUID(), OffsetDateTime.now())
        );

        when(transferHistoryFacade.findByPlayerId(playerId)).thenReturn(transfers);

        mockMvc.perform(get("/api/history/transfers/player/{playerId}", playerId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].playerId").value(playerId.toString()));
    }

    @Test
    void getTransfersByTeamId_shouldReturnTeamTransfers() throws Exception {
        UUID teamId = UUID.randomUUID();
        List<TransferHistoryDto> transfers = List.of(
                new TransferHistoryDto(UUID.randomUUID(), UUID.randomUUID(), teamId, UUID.randomUUID(), OffsetDateTime.now())
        );

        when(transferHistoryFacade.findByTeamId(teamId)).thenReturn(transfers);

        mockMvc.perform(get("/api/history/transfers/team/{teamId}", teamId)
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fromTeamId").value(teamId.toString()));
    }

}
