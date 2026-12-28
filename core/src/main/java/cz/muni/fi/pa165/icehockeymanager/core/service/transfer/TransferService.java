package cz.muni.fi.pa165.icehockeymanager.core.service.transfer;

import lombok.RequiredArgsConstructor;

import cz.muni.fi.pa165.icehockeymanager.common.event.PlayerReleasedEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.TransferCompletedEvent;
import cz.muni.fi.pa165.icehockeymanager.common.exception.BadRequestException;
import cz.muni.fi.pa165.icehockeymanager.common.exception.NotFoundException;
import cz.muni.fi.pa165.icehockeymanager.core.domain.league.League;
import cz.muni.fi.pa165.icehockeymanager.core.domain.player.Player;
import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import cz.muni.fi.pa165.icehockeymanager.core.messaging.CoreEventPublisher;
import cz.muni.fi.pa165.icehockeymanager.core.service.league.LeagueService;
import cz.muni.fi.pa165.icehockeymanager.core.service.player.PlayerService;
import cz.muni.fi.pa165.icehockeymanager.core.service.team.TeamService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final PlayerService playerService;
    private final TeamService teamService;
    private final LeagueService leagueService;
    private final CoreEventPublisher eventPublisher;

    public void buyFreeAgent(UUID teamId, UUID playerId) {

        League league = leagueService.getActiveLeague();
        validateTransferWindow(league);

        Team team = teamService.getTeamById(teamId);
        Player player = playerService.getPlayerById(playerId);

        if (player.getTeam() != null) {
            throw new BadRequestException("Player is not a free agent");
        }

        validateRosterSize(teamId, league, true);
        validateBudgetAndSalaryCap(team, player, league);

        teamService.addPlayer(teamId, playerId);
        teamService.deductBudget(teamId, player.getSalary());
        publishTransferCompletedEvent(league.getId(), team, player);
    }

    public void releasePlayer(UUID teamId, UUID playerId) {

        League league = leagueService.getActiveLeague();
        validateTransferWindow(league);

        Team team = teamService.getTeamById(teamId);
        Player player = playerService.getPlayerById(playerId);

        if (player.getTeam() == null || !teamId.equals(player.getTeam().getId())) {
            throw new NotFoundException("Player is not in the team");
        }

        validateRosterSize(teamId, league, false);

        teamService.removePlayer(teamId, playerId);
        teamService.refundBudget(teamId, player.getSalary());
        publishPlayerReleasedEvent(league.getId(), team, player);
    }

    private void validateTransferWindow(League league) {
        LocalDate now = LocalDate.now();

        if (league.getSettings() == null ||
                now.isBefore(league.getSettings().getTransferWindowStart()) ||
                now.isAfter(league.getSettings().getTransferWindowEnd())) {
            throw new BadRequestException("Transfer window is closed");
        }
    }

    private void validateBudgetAndSalaryCap(Team team, Player player, League league) {
        if (team.getBudget() < player.getSalary()) {
            throw new BadRequestException("Insufficient team budget");
        }

        Integer salaryCap = league.getSettings().getSalaryCap();
        if (salaryCap != null) {
            int currentPayroll = playerService.getPayrollByTeamId(team.getId());
            if (currentPayroll + player.getSalary() > salaryCap) {
                throw new BadRequestException("Salary cap exceeded");
            }
        }
    }

    private void validateRosterSize(UUID teamId, League league, boolean addingPlayer) {

        int currentSize = playerService.countByTeamId(teamId);
        int min = league.getSettings().getMinRosterSize();
        int max = league.getSettings().getMaxRosterSize();

        if (addingPlayer && currentSize + 1 > max) {
            throw new BadRequestException("Max roster size exceeded");
        }

        if (!addingPlayer && currentSize - 1 < min) {
            throw new BadRequestException("Min roster size violated");
        }
    }

    private void publishTransferCompletedEvent(Long leagueId, Team team, Player player) {
        List<UUID> recipientIds = recipientsFor(team);
        if (recipientIds.isEmpty()) {
            return;
        }

        eventPublisher.publishTransferCompleted(new TransferCompletedEvent(
                recipientIds,
                leagueId,
                team.getId(),
                player.getId(),
                player.getName(),
                team.getName(),
                OffsetDateTime.now(ZoneOffset.UTC)
        ));
    }

    private void publishPlayerReleasedEvent(Long leagueId, Team team, Player player) {
        List<UUID> recipientIds = recipientsFor(team);
        if (recipientIds.isEmpty()) {
            return;
        }

        eventPublisher.publishPlayerReleased(new PlayerReleasedEvent(
                recipientIds,
                leagueId,
                team.getId(),
                player.getId(),
                player.getName(),
                team.getName(),
                OffsetDateTime.now(ZoneOffset.UTC)
        ));
    }

    private List<UUID> recipientsFor(Team team) {
        return team.getManagerId() == null ? List.of() : List.of(team.getManagerId());
    }
}
