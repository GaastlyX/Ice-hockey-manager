package cz.muni.fi.pa165.icehockeymanager.history.messaging;

import cz.muni.fi.pa165.icehockeymanager.common.event.Queues;
import cz.muni.fi.pa165.icehockeymanager.common.event.LeagueFinishedEvent;
import cz.muni.fi.pa165.icehockeymanager.history.service.LeagueParticipationService;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LeagueFinishedEventListener {

    private final LeagueParticipationService leagueParticipationService;

    @JmsListener(destination = Queues.LEAGUE_FINISHED)
    public void onLeagueFinished(LeagueFinishedEvent event) {
        leagueParticipationService.recordParticipations(
                event.leagueId(),
                event.teamIds(),
                event.finishedAt()
        );
    }
}
