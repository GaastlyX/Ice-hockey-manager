package cz.muni.fi.pa165.icehockeymanager.history.repository;

import cz.muni.fi.pa165.icehockeymanager.history.domain.LeagueParticipationRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class LeagueParticipationRepositoryTest {

    @Autowired
    private LeagueParticipationRepository repository;

    @Test
    void findByTeamId_returnsOnlyThatTeamsRecords() {
        UUID teamA = UUID.randomUUID();
        UUID teamB = UUID.randomUUID();

        save(teamA, 1L);
        save(teamB, 1L);

        List<LeagueParticipationRecord> result = repository.findByTeamId(teamA);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTeamId()).isEqualTo(teamA);
    }

    @Test
    void findByTeamId_whenNoRecords_returnsEmptyList() {
        assertThat(repository.findByTeamId(UUID.randomUUID())).isEmpty();
    }

    @Test
    void findByTeamId_returnsMultipleLeaguesForSameTeam() {
        UUID teamId = UUID.randomUUID();

        save(teamId, 10L);
        save(teamId, 20L);
        save(teamId, 30L);

        List<LeagueParticipationRecord> result = repository.findByTeamId(teamId);

        assertThat(result).hasSize(3);
        assertThat(result).extracting(LeagueParticipationRecord::getTeamId)
                .containsOnly(teamId);
    }

    @Test
    void findByLeagueId_returnsOnlyThatLeaguesRecords() {
        Long leagueA = 10L;
        Long leagueB = 20L;

        save(UUID.randomUUID(), leagueA);
        save(UUID.randomUUID(), leagueB);

        List<LeagueParticipationRecord> result = repository.findByLeagueId(leagueA);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getLeagueId()).isEqualTo(leagueA);
    }

    @Test
    void findByLeagueId_whenNoRecords_returnsEmptyList() {
        assertThat(repository.findByLeagueId(999L)).isEmpty();
    }

    @Test
    void findByLeagueId_returnsMultipleTeamsForSameLeague() {
        Long leagueId = 5L;

        save(UUID.randomUUID(), leagueId);
        save(UUID.randomUUID(), leagueId);
        save(UUID.randomUUID(), leagueId);

        List<LeagueParticipationRecord> result = repository.findByLeagueId(leagueId);

        assertThat(result).hasSize(3);
        assertThat(result).extracting(LeagueParticipationRecord::getLeagueId)
                .containsOnly(leagueId);
    }

    @Test
    void save_persistsAllFields() {
        UUID teamId = UUID.randomUUID();
        Long leagueId = 7L;
        OffsetDateTime finishedAt = OffsetDateTime.now().minusDays(3);

        LeagueParticipationRecord saved = repository.saveAndFlush(LeagueParticipationRecord.builder()
                .teamId(teamId)
                .leagueId(leagueId)
                .finishedAt(finishedAt)
                .build());

        LeagueParticipationRecord fetched = repository.findById(saved.getId()).orElseThrow();
        assertThat(fetched.getId()).isNotNull();
        assertThat(fetched.getTeamId()).isEqualTo(teamId);
        assertThat(fetched.getLeagueId()).isEqualTo(leagueId);
        assertThat(fetched.getFinishedAt()).isEqualTo(finishedAt);
        assertThat(fetched.getRecordedAt()).isNotNull();
    }

    @Test
    void findByTeamId_doesNotReturnOtherTeamsRecords() {
        UUID target = UUID.randomUUID();
        save(target, 1L);
        save(UUID.randomUUID(), 1L);
        save(UUID.randomUUID(), 1L);

        List<LeagueParticipationRecord> result = repository.findByTeamId(target);

        assertThat(result).hasSize(1);
    }

    private LeagueParticipationRecord save(UUID teamId, Long leagueId) {
        return repository.save(LeagueParticipationRecord.builder()
                .teamId(teamId)
                .leagueId(leagueId)
                .finishedAt(OffsetDateTime.now().minusDays(7))
                .build());
    }
}
