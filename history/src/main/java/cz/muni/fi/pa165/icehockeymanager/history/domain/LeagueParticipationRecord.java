package cz.muni.fi.pa165.icehockeymanager.history.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "league_participation_history",
        indexes = {
                @Index(name = "idx_lph_team_id",   columnList = "teamId"),
                @Index(name = "idx_lph_league_id", columnList = "leagueId")
        }
)
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class LeagueParticipationRecord {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID teamId;

    @Column(nullable = false)
    private Long leagueId;

    @Column(nullable = false)
    private OffsetDateTime finishedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime recordedAt;
}
