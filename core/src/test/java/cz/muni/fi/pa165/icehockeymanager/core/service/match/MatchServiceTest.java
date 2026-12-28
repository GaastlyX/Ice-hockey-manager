package cz.muni.fi.pa165.icehockeymanager.core.service.match;

import cz.muni.fi.pa165.icehockeymanager.common.event.MatchFinishedEvent;
import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.Match;
import cz.muni.fi.pa165.icehockeymanager.core.domain.match.MatchEndingType;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.messaging.CoreEventPublisher;
import cz.muni.fi.pa165.icehockeymanager.core.repository.match.MatchRepository;
import cz.muni.fi.pa165.icehockeymanager.core.util.match.MatchTestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private MatchSchedulerService schedulerService;

    @Mock
    private MatchSimulatorService simulatorService;

    @Mock
    private CoreEventPublisher eventPublisher;

    @InjectMocks
    private MatchService matchService;

    @Test
    void findById_matchFound_returnsMatch() {
        UUID id = MatchTestDataFactory.matchEntity.getId();
        Mockito.when(matchRepository.findById(id)).thenReturn(Optional.of(MatchTestDataFactory.matchEntity));

        assertThat(matchService.findById(id)).isEqualTo(MatchTestDataFactory.matchEntity);
        Mockito.verify(matchRepository).findById(id);
    }

    @Test
    void findById_matchNotFound_throwsNotFoundException() {
        UUID id = UUID.randomUUID();
        Mockito.when(matchRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.findById(id))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Match with id");
    }

    @Test
    void findAllByLeague_matchesExist_returnsList() {
        List<Match> matches = List.of(MatchTestDataFactory.matchEntity, MatchTestDataFactory.playedMatchEntity);
        Mockito.when(matchRepository.findByLeague_Id(1L)).thenReturn(matches);

        assertThat(matchService.findAllByLeague(1L)).isEqualTo(matches);
        Mockito.verify(matchRepository).findByLeague_Id(1L);
    }

    @Test
    void findAllByLeague_noMatches_returnsEmptyList() {
        Mockito.when(matchRepository.findByLeague_Id(1L)).thenReturn(List.of());

        assertThat(matchService.findAllByLeague(1L)).isEmpty();
    }

    @Test
    void create_validMatch_savesMatch() {
        Match match = MatchTestDataFactory.matchEntity;
        Mockito.when(matchRepository.save(match)).thenReturn(match);

        assertThat(matchService.create(match)).isEqualTo(match);
        Mockito.verify(matchRepository).save(match);
    }

    @Test
    void create_sameTeams_throwsBadRequestException() {
        assertThatThrownBy(() -> matchService.create(MatchTestDataFactory.invalidMatchSameTeams))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Teams must be different");
    }

    @Test
    void create_pastDate_throwsBadRequestException() {
        assertThatThrownBy(() -> matchService.create(MatchTestDataFactory.playedMatchEntity))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Match date cannot be in the past");
    }

    @Test
    void update_validMatch_updatesAndSaves() {
        UUID id = MatchTestDataFactory.matchEntity.getId();
        Match existing = MatchTestDataFactory.matchEntity;

        Team newHome = Team.builder().id(UUID.randomUUID()).name("New Home").build();
        Team newAway = Team.builder().id(UUID.randomUUID()).name("New Away").build();
        Match updated = new Match();
        updated.setHomeTeam(newHome);
        updated.setAwayTeam(newAway);
        updated.setLeague(MatchTestDataFactory.LEAGUE);
        updated.setMatchDateTime(existing.getMatchDateTime().plusDays(1));

        Mockito.when(matchRepository.findById(id)).thenReturn(Optional.of(existing));
        Mockito.when(matchRepository.save(existing)).thenReturn(existing);

        Match result = matchService.update(id, updated);

        assertThat(result.getHomeTeam().getId()).isEqualTo(updated.getHomeTeam().getId());
        assertThat(result.getAwayTeam().getId()).isEqualTo(updated.getAwayTeam().getId());
        assertThat(result.getMatchDateTime()).isEqualTo(updated.getMatchDateTime());
        Mockito.verify(matchRepository).save(existing);
    }

    @Test
    void update_matchNotFound_throwsNotFoundException() {
        UUID id = UUID.randomUUID();
        Mockito.when(matchRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.update(id, MatchTestDataFactory.matchEntity))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_sameTeams_throwsBadRequestException() {
        assertThatThrownBy(() -> matchService.update(UUID.randomUUID(), MatchTestDataFactory.invalidMatchSameTeams))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Teams must be different");
    }

    @Test
    void update_pastDate_throwsBadRequestException() {
        assertThatThrownBy(() -> matchService.update(UUID.randomUUID(), MatchTestDataFactory.playedMatchEntity))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Match date cannot be in the past");
    }

    @Test
    void update_matchAlreadyPlayed_throwsBadRequestException() {
        UUID id = MatchTestDataFactory.playedMatchEntity.getId();
        Mockito.when(matchRepository.findById(id)).thenReturn(Optional.of(MatchTestDataFactory.playedMatchEntity));

        assertThatThrownBy(() -> matchService.update(id, MatchTestDataFactory.matchEntity))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Cannot modify a finished match");
    }

    @Test
    void delete_matchExists_callsDelete() {
        UUID id = MatchTestDataFactory.matchEntity.getId();
        Mockito.when(matchRepository.existsById(id)).thenReturn(true);

        matchService.delete(id);

        Mockito.verify(matchRepository).deleteById(id);
    }

    @Test
    void delete_matchNotFound_throwsNotFoundException() {
        UUID id = UUID.randomUUID();
        Mockito.when(matchRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> matchService.delete(id))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Match with id");
    }

    @Test
    void scheduleLeague_validInput_schedulesAndSavesMatches() {
        League league = League.builder().id(1L).name("Test").build();
        List<Team> teams = List.of(
                Team.builder().id(UUID.randomUUID()).build(),
                Team.builder().id(UUID.randomUUID()).build()
        );
        LocalDate startDate = LocalDate.now().plusDays(1);
        List<Match> scheduled = List.of(MatchTestDataFactory.matchEntity, MatchTestDataFactory.matchEntity);

        Mockito.when(schedulerService.schedule(league, teams, startDate)).thenReturn(scheduled);
        Mockito.when(matchRepository.saveAll(scheduled)).thenReturn(scheduled);

        assertThat(matchService.scheduleLeague(league, teams, startDate)).isEqualTo(scheduled);
        Mockito.verify(schedulerService).schedule(league, teams, startDate);
        Mockito.verify(matchRepository).saveAll(scheduled);
    }

    @Test
    void scheduleLeague_lessThanTwoTeams_throwsBadRequestException() {
        League league = League.builder().id(1L).build();
        List<Team> teams = List.of(Team.builder().id(UUID.randomUUID()).build());

        assertThatThrownBy(() -> matchService.scheduleLeague(league, teams, LocalDate.now().plusDays(1)))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("At least two teams are required");

        Mockito.verifyNoInteractions(schedulerService);
        Mockito.verify(matchRepository, Mockito.never()).saveAll(Mockito.any());
    }

    @Test
    void scheduleLeague_duplicateTeams_throwsBadRequestException() {
        League league = League.builder().id(1L).build();
        Team team = Team.builder().id(UUID.randomUUID()).build();

        assertThatThrownBy(() -> matchService.scheduleLeague(league, List.of(team, team), LocalDate.now().plusDays(1)))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Team list must not contain duplicates");

        Mockito.verifyNoInteractions(schedulerService);
        Mockito.verify(matchRepository, Mockito.never()).saveAll(Mockito.any());
    }

    @Test
    void finishMatch_validMatch_savesScoresAndPublishesEvents() {
        UUID homeManagerId = UUID.randomUUID();
        UUID awayManagerId = UUID.randomUUID();
        Team homeTeam = Team.builder().id(UUID.randomUUID()).name("Bruins").managerId(homeManagerId).build();
        Team awayTeam = Team.builder().id(UUID.randomUUID()).name("Canadiens").managerId(awayManagerId).build();
        League league = League.builder().id(1L).build();
        Match match = Match.builder()
                .id(UUID.randomUUID())
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .matchDateTime(OffsetDateTime.now(ZoneOffset.UTC).plusDays(1))
                .league(league)
                .build();

        Mockito.when(matchRepository.findById(match.getId())).thenReturn(Optional.of(match));
        Mockito.when(matchRepository.save(match)).thenReturn(match);

        matchService.finishMatch(match.getId(), 3, 1, MatchEndingType.REGULAR);

        assertThat(match.getHomeTeamScore()).isEqualTo(3);
        assertThat(match.getAwayTeamScore()).isEqualTo(1);
        assertThat(match.getMatchEndingType()).isEqualTo(MatchEndingType.REGULAR);
        Mockito.verify(matchRepository).save(match);
        Mockito.verify(eventPublisher).publishMatchFinished(
                Mockito.argThat(event ->
                        event.matchId().equals(match.getId())
                        && event.homeTeamId().equals(homeTeam.getId())
                        && event.awayTeamId().equals(awayTeam.getId())
                        && event.leagueId().equals(1L)
                        && event.homeScore() == 3
                        && event.awayScore() == 1
                )
        );
        Mockito.verify(eventPublisher).publishMatchResult(
                Mockito.argThat(event ->
                        event.recipientIds().containsAll(List.of(homeManagerId, awayManagerId))
                                && event.recipientIds().size() == 2
                                && event.matchId().equals(match.getId())
                                && event.homeTeamName().equals("Bruins")
                                && event.awayTeamName().equals("Canadiens")
                                && event.homeScore() == 3
                                && event.awayScore() == 1
                )
        );
    }

    @Test
    void finishMatch_matchNotFound_throwsNotFoundException() {
        UUID id = UUID.randomUUID();
        Mockito.when(matchRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.finishMatch(id, 2, 1, MatchEndingType.REGULAR))
                .isInstanceOf(NotFoundException.class);

        Mockito.verifyNoInteractions(eventPublisher);
    }

    @Test
    void finishMatch_alreadyPlayed_throwsBadRequestException() {
        Team homeTeam = Team.builder().id(UUID.randomUUID()).build();
        Team awayTeam = Team.builder().id(UUID.randomUUID()).build();
        Match played = Match.builder()
                .id(UUID.randomUUID())
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .matchDateTime(OffsetDateTime.now(ZoneOffset.UTC).minusDays(1))
                .league(League.builder().id(1L).build())
                .homeTeamScore(2)
                .awayTeamScore(1)
                .matchEndingType(MatchEndingType.REGULAR)
                .build();
        Mockito.when(matchRepository.findById(played.getId())).thenReturn(Optional.of(played));

        assertThatThrownBy(() -> matchService.finishMatch(played.getId(), 2, 0, MatchEndingType.REGULAR))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Match has already been played");

        Mockito.verifyNoInteractions(eventPublisher);
    }

    @Test
    void simulateMatch_computesScoresFromSimulatorAndPublishesEvents() {
        UUID homeManagerId = UUID.randomUUID();
        UUID awayManagerId = UUID.randomUUID();
        Team homeTeam = Team.builder().id(UUID.randomUUID()).name("Bruins").managerId(homeManagerId).build();
        Team awayTeam = Team.builder().id(UUID.randomUUID()).name("Canadiens").managerId(awayManagerId).build();
        League league = League.builder().id(1L).build();
        Match match = Match.builder()
                .id(UUID.randomUUID())
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .matchDateTime(OffsetDateTime.now(ZoneOffset.UTC).plusDays(1))
                .league(league)
                .build();
        MatchSimulatorService.SimulationResult result = new MatchSimulatorService.SimulationResult(2, 1, MatchEndingType.REGULAR, List.of());

        Mockito.when(matchRepository.findById(match.getId())).thenReturn(Optional.of(match));
        Mockito.when(matchRepository.save(match)).thenReturn(match);
        Mockito.when(simulatorService.simulate(homeTeam.getId(), awayTeam.getId())).thenReturn(result);

        matchService.simulateMatch(match.getId());

        assertThat(match.getHomeTeamScore()).isEqualTo(2);
        assertThat(match.getAwayTeamScore()).isEqualTo(1);
        assertThat(match.getMatchEndingType()).isEqualTo(MatchEndingType.REGULAR);
        Mockito.verify(eventPublisher).publishMatchFinished(Mockito.any(MatchFinishedEvent.class));
        Mockito.verify(eventPublisher).publishMatchResult(Mockito.any());
    }

    @Test
    void simulateMatch_matchNotFound_throwsNotFoundException() {
        UUID id = UUID.randomUUID();
        Mockito.when(matchRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> matchService.simulateMatch(id))
                .isInstanceOf(NotFoundException.class);

        Mockito.verifyNoInteractions(simulatorService, eventPublisher);
    }

    @Test
    void simulateMatch_alreadyPlayed_throwsBadRequestException() {
        Team homeTeam = Team.builder().id(UUID.randomUUID()).build();
        Team awayTeam = Team.builder().id(UUID.randomUUID()).build();
        Match played = Match.builder()
                .id(UUID.randomUUID())
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .matchDateTime(OffsetDateTime.now(ZoneOffset.UTC).minusDays(1))
                .league(League.builder().id(1L).build())
                .homeTeamScore(2)
                .awayTeamScore(1)
                .matchEndingType(MatchEndingType.REGULAR)
                .build();
        Mockito.when(matchRepository.findById(played.getId())).thenReturn(Optional.of(played));

        assertThatThrownBy(() -> matchService.simulateMatch(played.getId()))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Match has already been played");

        Mockito.verifyNoInteractions(simulatorService, eventPublisher);
    }

    @Test
    void finishMatch_shouldSkipNotificationEventWhenManagersMissing() {
        Team homeTeam = Team.builder().id(UUID.randomUUID()).name("Bruins").build();
        Team awayTeam = Team.builder().id(UUID.randomUUID()).name("Canadiens").build();
        League league = League.builder().id(1L).build();
        Match match = Match.builder()
                .id(UUID.randomUUID())
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .matchDateTime(OffsetDateTime.now(ZoneOffset.UTC).plusDays(1))
                .league(league)
                .build();

        Mockito.when(matchRepository.findById(match.getId())).thenReturn(Optional.of(match));
        Mockito.when(matchRepository.save(match)).thenReturn(match);

        matchService.finishMatch(match.getId(), 3, 1, MatchEndingType.REGULAR);

        Mockito.verify(eventPublisher).publishMatchFinished(Mockito.any(MatchFinishedEvent.class));
        Mockito.verify(eventPublisher, Mockito.never()).publishMatchResult(Mockito.any());
    }
}
