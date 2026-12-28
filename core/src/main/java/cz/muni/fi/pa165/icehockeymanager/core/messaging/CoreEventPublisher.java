package cz.muni.fi.pa165.icehockeymanager.core.messaging;

import cz.muni.fi.pa165.icehockeymanager.common.event.Queues;
import cz.muni.fi.pa165.icehockeymanager.common.event.LeagueFinishedEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.MatchFinishedEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.MatchResultEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.PlayerReleasedEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.TransferCompletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CoreEventPublisher {

    private final JmsTemplate jmsTemplate;

    public void publishMatchFinished(MatchFinishedEvent event) {
        jmsTemplate.convertAndSend(Queues.MATCH_FINISHED, event);
    }

    public void publishMatchResult(MatchResultEvent event) {
        jmsTemplate.convertAndSend(Queues.MATCH_RESULT, event);
    }

    public void publishTransferCompleted(TransferCompletedEvent event) {
        jmsTemplate.convertAndSend(Queues.TRANSFER_COMPLETED_HISTORY, event);
        jmsTemplate.convertAndSend(Queues.TRANSFER_COMPLETED_NOTIFICATION, event);
    }

    public void publishPlayerReleased(PlayerReleasedEvent event) {
        jmsTemplate.convertAndSend(Queues.PLAYER_RELEASED_HISTORY, event);
        jmsTemplate.convertAndSend(Queues.PLAYER_RELEASED_NOTIFICATION, event);
    }

    public void publishLeagueFinished(LeagueFinishedEvent event) {
        jmsTemplate.convertAndSend(Queues.LEAGUE_FINISHED, event);
    }
}
