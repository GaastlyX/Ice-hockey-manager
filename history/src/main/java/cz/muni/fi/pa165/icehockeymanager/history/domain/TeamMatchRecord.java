package cz.muni.fi.pa165.icehockeymanager.history.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "team_match_history",
        indexes = {
                @Index(name = "idx_tmh_team_id",              columnList = "teamId"),
                @Index(name = "idx_tmh_team_league",          columnList = "teamId, leagueId"),
                @Index(name = "idx_tmh_team_opponent",        columnList = "teamId, opponentId"),
                @Index(name = "idx_tmh_team_played_at",       columnList = "teamId, playedAt")
        }
)
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TeamMatchRecord {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID teamId;

    @Column(nullable = false)
    private UUID opponentId;

    @Column(nullable = false)
    private Long leagueId;

    @Column(nullable = false)
    private UUID matchId;

    @Column(nullable = false)
    private int goalsScored;

    @Column(nullable = false)
    private int goalsConceded;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MatchResult result;

    @Column(nullable = false)
    private boolean wasHome;

    @Column(nullable = false)
    private OffsetDateTime playedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime recordedAt;
}
