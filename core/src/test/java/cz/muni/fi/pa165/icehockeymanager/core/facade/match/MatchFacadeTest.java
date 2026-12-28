package cz.muni.fi.pa165.icehockeymanager.core.facade.match;

import cz.muni.fi.pa165.icehockeymanager.core.domain.match.Match;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.MatchEndingType;
import cz.muni.fi.pa165.icehockeymanager.core.dto.match.FinishMatchRequest;
import cz.muni.fi.pa165.icehockeymanager.core.dto.match.MatchDto;
import cz.muni.fi.pa165.icehockeymanager.core.mappers.match.MatchMapper;
import cz.muni.fi.pa165.icehockeymanager.core.service.match.MatchService;
import cz.muni.fi.pa165.icehockeymanager.core.util.match.MatchTestDataFactory;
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
class MatchFacadeTest {

    @Mock
    private MatchService matchService;

    @Mock
    private MatchMapper matchMapper;

    @InjectMocks
    private MatchFacade matchFacade;

    @Test
    void findAllByLeague_matchesExist_returnsDtoList() {
        List<Match> entities = List.of(MatchTestDataFactory.matchEntity, MatchTestDataFactory.playedMatchEntity);
        MatchDto dto = MatchTestDataFactory.matchDto;

        Mockito.when(matchMapper.mapToDto(MatchTestDataFactory.matchEntity)).thenReturn(dto);
        Mockito.when(matchMapper.mapToDto(MatchTestDataFactory.playedMatchEntity)).thenReturn(dto);
        Mockito.when(matchService.findAllByLeague(1L)).thenReturn(entities);

        List<MatchDto> result = matchFacade.findAllByLeague(1L);

        assertThat(result).hasSize(2).containsOnly(dto);
        Mockito.verify(matchService).findAllByLeague(1L);
    }

    @Test
    void findAllByLeague_noMatches_returnsEmptyList() {
        Mockito.when(matchService.findAllByLeague(1L)).thenReturn(List.of());

        assertThat(matchFacade.findAllByLeague(1L)).isEmpty();
        Mockito.verify(matchService).findAllByLeague(1L);
    }

    @Test
    void finishMatch_delegatesToServiceAndMapsResult() {
        UUID id = UUID.randomUUID();
        FinishMatchRequest request = new FinishMatchRequest(3, 1, MatchEndingType.REGULAR);
        Match entity = MatchTestDataFactory.matchEntity;
        MatchDto dto = MatchTestDataFactory.matchDto;

        Mockito.when(matchService.finishMatch(id, 3, 1, MatchEndingType.REGULAR)).thenReturn(entity);
        Mockito.when(matchMapper.mapToDto(entity)).thenReturn(dto);

        MatchDto result = matchFacade.finishMatch(id, request);

        assertThat(result).isEqualTo(dto);
        Mockito.verify(matchService).finishMatch(id, 3, 1, MatchEndingType.REGULAR);
    }

    @Test
    void simulateMatch_delegatesToServiceAndMapsResult() {
        UUID id = UUID.randomUUID();
        Match entity = MatchTestDataFactory.matchEntity;
        MatchDto dto = MatchTestDataFactory.matchDto;

        Mockito.when(matchService.simulateMatch(id)).thenReturn(entity);
        Mockito.when(matchMapper.mapToDto(entity)).thenReturn(dto);

        MatchDto result = matchFacade.simulateMatch(id);

        assertThat(result).isEqualTo(dto);
        Mockito.verify(matchService).simulateMatch(id);
    }
}