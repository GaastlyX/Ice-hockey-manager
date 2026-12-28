package cz.muni.fi.pa165.icehockeymanager.history.messaging;

import cz.muni.fi.pa165.icehockeymanager.common.event.Queues;
import cz.muni.fi.pa165.icehockeymanager.common.event.MatchFinishedEvent;
import cz.muni.fi.pa165.icehockeymanager.history.service.PlayerMatchHistoryService;
import cz.muni.fi.pa165.icehockeymanager.history.service.TeamMatchHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MatchFinishedEventListener {

    private final TeamMatchHistoryService historyService;
    private final PlayerMatchHistoryService playerMatchHistoryService;

    @JmsListener(destination = Queues.MATCH_FINISHED)
    public void onMatchFinished(MatchFinishedEvent event) {
        historyService.recordMatchResult(
                event.matchId(),
                event.homeTeamId(),
                event.awayTeamId(),
                event.leagueId(),
                event.homeScore(),
                event.awayScore(),
                event.playedAt()
        );
        playerMatchHistoryService.recordPlayerStats(event.matchId(), event.playedAt(), event.playerStats());
    }
}
