package cz.muni.fi.pa165.icehockeymanager.core.service.transfer;

import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.LeagueSettings;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Position;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.messaging.CoreEventPublisher;
import cz.muni.fi.pa165.icehockeymanager.core.service.league.LeagueService;
import cz.muni.fi.pa165.icehockeymanager.core.service.player.PlayerService;
import cz.muni.fi.pa165.icehockeymanager.core.service.team.TeamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private PlayerService playerService;

    @Mock
    private TeamService teamService;

    @Mock
    private LeagueService leagueService;

    @Mock
    private CoreEventPublisher eventPublisher;

    private TransferService transferService;

    @BeforeEach
    void setUp() {
        transferService = new TransferService(playerService, teamService, leagueService, eventPublisher);
    }

    @Test
    void buyFreeAgent_shouldAddPlayerToTeam() {
        Long leagueId = 1L;
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID managerId = UUID.randomUUID();

        when(leagueService.getActiveLeague()).thenReturn(league(1, 5, true));
        when(teamService.getTeamById(teamId)).thenReturn(team(teamId, managerId, 1_000_000L));
        when(playerService.getPlayerById(playerId)).thenReturn(freeAgent(playerId, 500_000));
        when(playerService.countByTeamId(teamId)).thenReturn(0);
        when(playerService.getPayrollByTeamId(teamId)).thenReturn(0);
        when(teamService.addPlayer(teamId, playerId)).thenReturn(team(teamId, managerId, 1_000_000L));

        transferService.buyFreeAgent(teamId, playerId);

        verify(teamService).addPlayer(teamId, playerId);
        verify(teamService).deductBudget(teamId, 500_000);
        verify(eventPublisher).publishTransferCompleted(org.mockito.ArgumentMatchers.argThat(event ->
                event.recipientIds().contains(managerId)
                        && event.leagueId().equals(leagueId)
                        && event.teamId().equals(teamId)
                        && event.playerId().equals(playerId)
                        && event.playerName().equals("Player")
                        && event.teamName().equals("Team")
        ));
    }

    @Test
    void buyFreeAgent_shouldFailWhenTransferWindowIsClosed() {
        when(leagueService.getActiveLeague()).thenReturn(league(1, 5, false));

        assertThatThrownBy(() -> transferService.buyFreeAgent(UUID.randomUUID(), UUID.randomUUID()))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Transfer window is closed");

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void buyFreeAgent_shouldFailWhenPlayerIsNotFreeAgent() {
        Long leagueId = 1L;
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID otherTeamId = UUID.randomUUID();

        when(leagueService.getActiveLeague()).thenReturn(league(1, 5, true));
        when(teamService.getTeamById(teamId)).thenReturn(team(teamId, UUID.randomUUID(), 1_000_000L));
        when(playerService.getPlayerById(playerId)).thenReturn(playerInTeam(playerId, otherTeamId));

        assertThatThrownBy(() -> transferService.buyFreeAgent(teamId, playerId))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Player is not a free agent");

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void buyFreeAgent_shouldFailWhenMaxRosterSizeWouldBeExceeded() {
        Long leagueId = 1L;
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        when(leagueService.getActiveLeague()).thenReturn(league(1, 1, true));
        when(teamService.getTeamById(teamId)).thenReturn(team(teamId, UUID.randomUUID(), 1_000_000L));
        when(playerService.getPlayerById(playerId)).thenReturn(freeAgent(playerId, 500_000));
        when(playerService.countByTeamId(teamId)).thenReturn(1);

        assertThatThrownBy(() -> transferService.buyFreeAgent(teamId, playerId))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Max roster size exceeded");

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void releasePlayer_shouldRemovePlayerFromTeamAndPublishEvent() {
        Long leagueId = 1L;
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID managerId = UUID.randomUUID();

        when(leagueService.getActiveLeague()).thenReturn(league(1, 5, true));
        when(teamService.getTeamById(teamId)).thenReturn(team(teamId, managerId, 500_000L));
        when(playerService.getPlayerById(playerId)).thenReturn(playerInTeam(playerId, teamId, 500_000));
        when(playerService.countByTeamId(teamId)).thenReturn(2);
        when(teamService.removePlayer(teamId, playerId)).thenReturn(team(teamId, managerId, 500_000L));

        transferService.releasePlayer(teamId, playerId);

        verify(teamService).removePlayer(teamId, playerId);
        verify(teamService).refundBudget(teamId, 500_000);
        verify(eventPublisher).publishPlayerReleased(org.mockito.ArgumentMatchers.argThat(event ->
                event.recipientIds().contains(managerId)
                        && event.leagueId().equals(leagueId)
                        && event.teamId().equals(teamId)
                        && event.playerId().equals(playerId)
                        && event.playerName().equals("Player")
                        && event.teamName().equals("Team")
        ));
    }

    @Test
    void releasePlayer_shouldFailWhenPlayerIsNotInTeam() {
        Long leagueId = 1L;
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        when(leagueService.getActiveLeague()).thenReturn(league(1, 5, true));
        when(teamService.getTeamById(teamId)).thenReturn(team(teamId, UUID.randomUUID(), 1_000_000L));
        when(playerService.getPlayerById(playerId)).thenReturn(freeAgent(playerId, 500_000));

        assertThatThrownBy(() -> transferService.releasePlayer(teamId, playerId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Player is not in the team");

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void releasePlayer_shouldFailWhenMinRosterSizeWouldBeViolated() {
        Long leagueId = 1L;
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        when(leagueService.getActiveLeague()).thenReturn(league(2, 5, true));
        when(teamService.getTeamById(teamId)).thenReturn(team(teamId, UUID.randomUUID(), 1_000_000L));
        when(playerService.getPlayerById(playerId)).thenReturn(playerInTeam(playerId, teamId));
        when(playerService.countByTeamId(teamId)).thenReturn(2);

        assertThatThrownBy(() -> transferService.releasePlayer(teamId, playerId))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Min roster size violated");

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void buyFreeAgent_shouldSkipEventWhenManagerIsMissing() {
        Long leagueId = 1L;
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        when(leagueService.getActiveLeague()).thenReturn(league(1, 5, true));
        when(teamService.getTeamById(teamId)).thenReturn(team(teamId, null, 1_000_000L));
        when(playerService.getPlayerById(playerId)).thenReturn(freeAgent(playerId, 500_000));
        when(playerService.countByTeamId(teamId)).thenReturn(0);
        when(playerService.getPayrollByTeamId(teamId)).thenReturn(0);
        when(teamService.addPlayer(teamId, playerId)).thenReturn(team(teamId, null, 1_000_000L));

        transferService.buyFreeAgent(teamId, playerId);

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void buyFreeAgent_shouldFailWhenBudgetIsInsufficient() {
        Long leagueId = 1L;
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        when(leagueService.getActiveLeague()).thenReturn(league(1, 5, true));
        when(teamService.getTeamById(teamId)).thenReturn(team(teamId, UUID.randomUUID(), 100_000L));
        when(playerService.getPlayerById(playerId)).thenReturn(freeAgent(playerId, 500_000));
        when(playerService.countByTeamId(teamId)).thenReturn(0);

        assertThatThrownBy(() -> transferService.buyFreeAgent(teamId, playerId))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Insufficient team budget");

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void buyFreeAgent_shouldFailWhenSalaryCapWouldBeExceeded() {
        Long leagueId = 1L;
        UUID teamId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        when(leagueService.getActiveLeague()).thenReturn(leagueWithCap(1, 5, true, 1_000_000));
        when(teamService.getTeamById(teamId)).thenReturn(team(teamId, UUID.randomUUID(), 5_000_000L));
        when(playerService.getPlayerById(playerId)).thenReturn(freeAgent(playerId, 200_000));
        when(playerService.countByTeamId(teamId)).thenReturn(2);
        when(playerService.getPayrollByTeamId(teamId)).thenReturn(900_000);

        assertThatThrownBy(() -> transferService.buyFreeAgent(teamId, playerId))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Salary cap exceeded");

        verifyNoInteractions(eventPublisher);
    }

    private League league(int minRosterSize, int maxRosterSize, boolean transferWindowOpen) {
        return leagueWithCap(minRosterSize, maxRosterSize, transferWindowOpen, 100_000_000);
    }

    private League leagueWithCap(int minRosterSize, int maxRosterSize, boolean transferWindowOpen, int salaryCap) {
        LocalDate today = LocalDate.now();
        League league = new League();
        league.setId(1L);
        league.setSettings(new LeagueSettings(
                salaryCap,
                minRosterSize,
                maxRosterSize,
                transferWindowOpen ? today.minusDays(1) : today.plusDays(1),
                transferWindowOpen ? today.plusDays(1) : today.plusDays(10)
        ));
        return league;
    }

    private Team team(UUID teamId, UUID managerId, long budget) {
        return Team.builder()
                .id(teamId)
                .name("Team")
                .managerId(managerId)
                .budget(budget)
                .build();
    }

    private Player freeAgent(UUID playerId, int salary) {
        return Player.builder()
                .id(playerId)
                .name("Player")
                .nationality("Czech")
                .position(Position.FORWARD)
                .age(25)
                .shootingAccuracy(80)
                .speed(80)
                .endurance(80)
                .defensiveAbility(80)
                .currentForm(80)
                .salary(salary)
                .build();
    }

    private Player playerInTeam(UUID playerId, UUID teamId) {
        Player p = freeAgent(playerId, 500_000);
        p.setTeam(Team.builder().id(teamId).build());
        return p;
    }

    private Player playerInTeam(UUID playerId, UUID teamId, int salary) {
        Player p = freeAgent(playerId, salary);
        p.setTeam(Team.builder().id(teamId).build());
        return p;
    }
}
