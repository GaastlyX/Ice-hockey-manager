package cz.muni.fi.pa165.icehockeymanager.core.controller.match;

import cz.muni.fi.pa165.icehockeymanager.common.exception.GlobalExceptionHandler;
import cz.muni.fi.pa165.icehockeymanager.core.config.SecurityConfig;
import cz.muni.fi.pa165.icehockeymanager.core.dto.match.MatchDto;
import cz.muni.fi.pa165.icehockeymanager.core.facade.match.MatchFacade;
import cz.muni.fi.pa165.icehockeymanager.core.util.match.MatchTestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MatchController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
class MatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MatchFacade matchFacade;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void findAllByLeague_happyPath() throws Exception {
        MatchDto dto = MatchTestDataFactory.matchDto;
        when(matchFacade.findAllByLeague(1L)).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/matches/league/1")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].leagueId").value(1));
    }

    @Test
    void findAllByLeague_noMatches_returnsEmptyList() throws Exception {
        when(matchFacade.findAllByLeague(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/matches/league/1")
                        .with(jwt().jwt(t -> t.claim("role", "MANAGER")).authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}
