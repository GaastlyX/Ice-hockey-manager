package cz.muni.fi.pa165.icehockeymanager.core.controller.messaging;

import cz.muni.fi.pa165.icehockeymanager.common.event.Queues;
import cz.muni.fi.pa165.icehockeymanager.common.event.MatchFinishedEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.MatchResultEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.PlayerReleasedEvent;
import cz.muni.fi.pa165.icehockeymanager.common.event.TransferCompletedEvent;
import cz.muni.fi.pa165.icehockeymanager.core.messaging.CoreEventPublisher;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/test/messaging")
@Tag(name = "Messaging Test", description = "Publish test events to Artemis queues")
public class MessagingTestController {

    private final CoreEventPublisher publisher;

    @Autowired
    public MessagingTestController(CoreEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Operation(summary = "Publish a test MatchFinishedEvent to queue: " + Queues.MATCH_FINISHED)
    @ApiResponse(responseCode = "200", description = "Event published",
            content = @Content(schema = @Schema(implementation = MatchFinishedEvent.class)))
    @PostMapping("/match-finished")
    public MatchFinishedEvent publishMatchFinished() {
        MatchFinishedEvent event = new MatchFinishedEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                1L,
                3,
                1,
                OffsetDateTime.now(ZoneOffset.UTC),
                List.of()
        );
        publisher.publishMatchFinished(event);
        return event;
    }

    @Operation(summary = "Publish a test MatchResultEvent to queue: " + Queues.MATCH_RESULT)
    @ApiResponse(responseCode = "200", description = "Event published",
            content = @Content(schema = @Schema(implementation = MatchResultEvent.class)))
    @PostMapping("/match-result")
    public MatchResultEvent publishMatchResult() {
        MatchResultEvent event = new MatchResultEvent(
                List.of(UUID.randomUUID(), UUID.randomUUID()),
                UUID.randomUUID(),
                1L,
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Home Team",
                "Test Away Team",
                3,
                1,
                OffsetDateTime.now(ZoneOffset.UTC)
        );
        publisher.publishMatchResult(event);
        return event;
    }

    @Operation(summary = "Publish a test TransferCompletedEvent to queues: " + Queues.TRANSFER_COMPLETED_HISTORY + ", " + Queues.TRANSFER_COMPLETED_NOTIFICATION)
    @ApiResponse(responseCode = "200", description = "Event published",
            content = @Content(schema = @Schema(implementation = TransferCompletedEvent.class)))
    @PostMapping("/transfer-completed")
    public TransferCompletedEvent publishTransferCompleted() {
        TransferCompletedEvent event = new TransferCompletedEvent(
                List.of(UUID.randomUUID(), UUID.randomUUID()),
                1L,
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Player",
                "Test Team",
                OffsetDateTime.now(ZoneOffset.UTC)
        );
        publisher.publishTransferCompleted(event);
        return event;
    }

    @Operation(summary = "Publish a test PlayerReleasedEvent to queues: " + Queues.PLAYER_RELEASED_HISTORY + ", " + Queues.PLAYER_RELEASED_NOTIFICATION)
    @ApiResponse(responseCode = "200", description = "Event published",
            content = @Content(schema = @Schema(implementation = PlayerReleasedEvent.class)))
    @PostMapping("/player-released")
    public PlayerReleasedEvent publishPlayerReleased() {
        PlayerReleasedEvent event = new PlayerReleasedEvent(
                List.of(UUID.randomUUID(), UUID.randomUUID()),
                1L,
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Test Player",
                "Test Team",
                OffsetDateTime.now(ZoneOffset.UTC)
        );
        publisher.publishPlayerReleased(event);
        return event;
    }
}