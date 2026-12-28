package cz.muni.fi.pa165.icehockeymanager.history.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "player_match_history",
        indexes = {
                @Index(name = "idx_pmh_player_id", columnList = "playerId"),
                @Index(name = "idx_pmh_match_id",  columnList = "matchId")
        }
)
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PlayerMatchRecord {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID playerId;

    @Column(nullable = false)
    private UUID teamId;

    @Column(nullable = false)
    private UUID matchId;

    @Column(nullable = false)
    private int goals;

    @Column(nullable = false)
    private int assists;

    @Column(nullable = false)
    private OffsetDateTime playedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime recordedAt;
}