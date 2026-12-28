package cz.muni.fi.pa165.icehockeymanager.history.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "transfer_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class TransferHistory {
    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID playerId;

    @Column(nullable = true)
    private UUID fromTeamId;

    @Column(nullable = true)
    private UUID toTeamId;

    @Column(nullable = false)
    private OffsetDateTime transferredAt;
}
