package cz.muni.fi.pa165.icehockeymanager.core.facade.match;

import cz.muni.fi.pa165.icehockeymanager.core.dto.match.FinishMatchRequest;
import cz.muni.fi.pa165.icehockeymanager.core.dto.match.MatchDto;
import cz.muni.fi.pa165.icehockeymanager.core.mappers.match.MatchMapper;
import cz.muni.fi.pa165.icehockeymanager.core.service.match.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MatchFacade {

    private final MatchService matchService;
    private final MatchMapper matchMapper;

    @Transactional(readOnly = true)
    public List<MatchDto> findAllByLeague(Long leagueId) {
        return matchService.findAllByLeague(leagueId)
                .stream()
                .map(matchMapper::mapToDto)
                .toList();
    }

    @Transactional
    public MatchDto finishMatch(UUID id, FinishMatchRequest request) {
        return matchMapper.mapToDto(
                matchService.finishMatch(id, request.homeScore(), request.awayScore(), request.endingType())
        );
    }

    @Transactional
    public MatchDto simulateMatch(UUID id) {
        return matchMapper.mapToDto(matchService.simulateMatch(id));
    }
}
