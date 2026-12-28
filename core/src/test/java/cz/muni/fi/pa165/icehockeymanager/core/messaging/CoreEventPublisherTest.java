package cz.muni.fi.pa165.icehockeymanager.core.messaging;

import cz.muni.fi.pa165.icehockeymanager.common.event.Queues;
import cz.muni.fi.pa165.icehockeymanager.common.event.MatchFinishedEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.Queues;
import cz.muni.fi.pa165.icehockeymanager.common.event.MatchResultEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.Queues;
import cz.muni.fi.pa165.icehockeymanager.common.event.PlayerReleasedEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.Queues;
import cz.muni.fi.pa165.icehockeymanager.common.event.TransferCompletedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jms.core.JmsTemplate;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CoreEventPublisherTest {

    @Mock
    private JmsTemplate jmsTemplate;

    @InjectMocks
    private CoreEventPublisher publisher;

    @Test
    void publishMatchFinished_sendsToCorrectQueue() {
        MatchFinishedEvent event = new MatchFinishedEvent(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                1L, 3, 1, OffsetDateTime.now().minusHours(2), List.of()
        );

        publisher.publishMatchFinished(event);

        verify(jmsTemplate).convertAndSend(Queues.MATCH_FINISHED, event);
    }

    @Test
    void publishMatchResult_sendsToCorrectQueue() {
        MatchResultEvent event = new MatchResultEvent(
                List.of(UUID.randomUUID()),
                UUID.randomUUID(),
                1L,
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Bruins",
                "Canadiens",
                3,
                1,
                OffsetDateTime.now()
        );

        publisher.publishMatchResult(event);

        verify(jmsTemplate).convertAndSend(Queues.MATCH_RESULT, event);
    }

    @Test
    void publishTransferCompleted_sendsToCorrectQueue() {
        TransferCompletedEvent event = new TransferCompletedEvent(
                List.of(UUID.randomUUID()),
                1L,
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Player",
                "Bruins",
                OffsetDateTime.now()
        );

        publisher.publishTransferCompleted(event);

        verify(jmsTemplate).convertAndSend(Queues.TRANSFER_COMPLETED_HISTORY, event);
        verify(jmsTemplate).convertAndSend(Queues.TRANSFER_COMPLETED_NOTIFICATION, event);
    }

    @Test
    void publishPlayerReleased_sendsToCorrectQueue() {
        PlayerReleasedEvent event = new PlayerReleasedEvent(
                List.of(UUID.randomUUID()),
                1L,
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Player",
                "Bruins",
                OffsetDateTime.now()
        );

        publisher.publishPlayerReleased(event);

        verify(jmsTemplate).convertAndSend(Queues.PLAYER_RELEASED_HISTORY, event);
        verify(jmsTemplate).convertAndSend(Queues.PLAYER_RELEASED_NOTIFICATION, event);
    }
}
