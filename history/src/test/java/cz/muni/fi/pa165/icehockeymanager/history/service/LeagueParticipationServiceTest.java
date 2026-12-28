package cz.muni.fi.pa165.icehockeymanager.history.service;

import cz.muni.fi.pa165.icehockeymanager.history.repository.LeagueParticipationRepository;
import cz.muni.fi.pa165.icehockeymanager.history.domain.LeagueParticipationRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeagueParticipationServiceTest {

    @Mock
    private LeagueParticipationRepository repository;

    @InjectMocks
    private LeagueParticipationService service;

    @Test
    void recordParticipations_savesOneRecordPerTeam() {
        Long leagueId = 1L;
        UUID team1 = UUID.randomUUID();
        UUID team2 = UUID.randomUUID();
        OffsetDateTime finishedAt = OffsetDateTime.now();

        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.recordParticipations(leagueId, List.of(team1, team2), finishedAt);

        ArgumentCaptor<LeagueParticipationRecord> captor =
                ArgumentCaptor.forClass(LeagueParticipationRecord.class);
        verify(repository, times(2)).save(captor.capture());

        List<LeagueParticipationRecord> saved = captor.getAllValues();
        assertThat(saved).extracting(LeagueParticipationRecord::getTeamId)
                .containsExactlyInAnyOrder(team1, team2);
        assertThat(saved).extracting(LeagueParticipationRecord::getLeagueId)
                .containsOnly(leagueId);
        assertThat(saved).extracting(LeagueParticipationRecord::getFinishedAt)
                .containsOnly(finishedAt);
    }

    @Test
    void recordParticipations_noTeams_savesNothing() {
        service.recordParticipations(1L, List.of(), OffsetDateTime.now());

        verify(repository, times(0)).save(any());
    }

    @Test
    void findByLeague_delegatesToRepository() {
        Long leagueId = 1L;
        LeagueParticipationRecord record = LeagueParticipationRecord.builder()
                .id(UUID.randomUUID()).teamId(UUID.randomUUID()).leagueId(leagueId)
                .finishedAt(OffsetDateTime.now()).recordedAt(OffsetDateTime.now()).build();
        when(repository.findByLeagueId(leagueId)).thenReturn(List.of(record));

        List<LeagueParticipationRecord> result = service.findByLeague(leagueId);

        assertThat(result).containsExactly(record);
        verify(repository).findByLeagueId(leagueId);
    }

    @Test
    void findByTeam_delegatesToRepository() {
        UUID teamId = UUID.randomUUID();
        LeagueParticipationRecord record = LeagueParticipationRecord.builder()
                .id(UUID.randomUUID()).teamId(teamId).leagueId(1L)
                .finishedAt(OffsetDateTime.now()).recordedAt(OffsetDateTime.now()).build();
        when(repository.findByTeamId(teamId)).thenReturn(List.of(record));

        List<LeagueParticipationRecord> result = service.findByTeam(teamId);

        assertThat(result).containsExactly(record);
        verify(repository).findByTeamId(teamId);
    }
}
