package cz.muni.fi.pa165.icehockeymanager.history.facade;

import cz.muni.fi.pa165.icehockeymanager.history.domain.LeagueParticipationRecord;
import cz.muni.fi.pa165.icehockeymanager.history.dto.LeagueParticipationRecordDto;
import cz.muni.fi.pa165.icehockeymanager.history.mappers.LeagueParticipationRecordMapper;
import cz.muni.fi.pa165.icehockeymanager.history.service.LeagueParticipationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeagueParticipationFacadeTest {

    @Mock
    private LeagueParticipationService service;

    @Mock
    private LeagueParticipationRecordMapper mapper;

    @InjectMocks
    private LeagueParticipationFacade facade;

    @Test
    void findByLeague_delegatesAndMapsResults() {
        Long leagueId = 1L;
        LeagueParticipationRecord entity = buildEntity(UUID.randomUUID(), leagueId);
        LeagueParticipationRecordDto dto = buildDto(entity.getTeamId(), leagueId);

        when(service.findByLeague(leagueId)).thenReturn(List.of(entity));
        when(mapper.mapToDto(entity)).thenReturn(dto);

        List<LeagueParticipationRecordDto> result = facade.findByLeague(leagueId);

        assertThat(result).containsExactly(dto);
        verify(service).findByLeague(leagueId);
        verify(mapper).mapToDto(entity);
    }

    @Test
    void findByLeague_whenEmpty_returnsEmptyList() {
        Long leagueId = 99L;
        when(service.findByLeague(leagueId)).thenReturn(List.of());

        List<LeagueParticipationRecordDto> result = facade.findByLeague(leagueId);

        assertThat(result).isEmpty();
        verify(service).findByLeague(leagueId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByTeam_delegatesAndMapsResults() {
        UUID teamId = UUID.randomUUID();
        LeagueParticipationRecord entity = buildEntity(teamId, 2L);
        LeagueParticipationRecordDto dto = buildDto(teamId, 2L);

        when(service.findByTeam(teamId)).thenReturn(List.of(entity));
        when(mapper.mapToDto(entity)).thenReturn(dto);

        List<LeagueParticipationRecordDto> result = facade.findByTeam(teamId);

        assertThat(result).containsExactly(dto);
        verify(service).findByTeam(teamId);
        verify(mapper).mapToDto(entity);
    }

    @Test
    void findByTeam_whenEmpty_returnsEmptyList() {
        UUID teamId = UUID.randomUUID();
        when(service.findByTeam(teamId)).thenReturn(List.of());

        List<LeagueParticipationRecordDto> result = facade.findByTeam(teamId);

        assertThat(result).isEmpty();
        verify(service).findByTeam(teamId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByLeague_multipleMappedResults() {
        Long leagueId = 5L;
        UUID teamA = UUID.randomUUID();
        UUID teamB = UUID.randomUUID();
        LeagueParticipationRecord entityA = buildEntity(teamA, leagueId);
        LeagueParticipationRecord entityB = buildEntity(teamB, leagueId);
        LeagueParticipationRecordDto dtoA = buildDto(teamA, leagueId);
        LeagueParticipationRecordDto dtoB = buildDto(teamB, leagueId);

        when(service.findByLeague(leagueId)).thenReturn(List.of(entityA, entityB));
        when(mapper.mapToDto(entityA)).thenReturn(dtoA);
        when(mapper.mapToDto(entityB)).thenReturn(dtoB);

        List<LeagueParticipationRecordDto> result = facade.findByLeague(leagueId);

        assertThat(result).hasSize(2).containsExactly(dtoA, dtoB);
        verify(mapper, times(2)).mapToDto(any());
    }

    private LeagueParticipationRecord buildEntity(UUID teamId, Long leagueId) {
        return LeagueParticipationRecord.builder()
                .id(UUID.randomUUID())
                .teamId(teamId)
                .leagueId(leagueId)
                .finishedAt(OffsetDateTime.now().minusDays(1))
                .build();
    }

    private LeagueParticipationRecordDto buildDto(UUID teamId, Long leagueId) {
        return new LeagueParticipationRecordDto(
                UUID.randomUUID(),
                teamId,
                leagueId,
                OffsetDateTime.now().minusDays(1),
                OffsetDateTime.now()
        );
    }
}
