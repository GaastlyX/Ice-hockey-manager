package cz.muni.fi.pa165.icehockeymanager.core.domain.player;

import cz.muni.fi.pa165.icehockeymanager.core.domain.team.Team;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "players")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Player {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 60)
    private String nationality;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Position position;

    @Column(nullable = false)
    private int age;

    @Column(nullable = false)
    private int shootingAccuracy;

    @Column(nullable = false)
    private int speed;

    @Column(nullable = false)
    private int endurance;

    @Column(nullable = false)
    private int defensiveAbility;

    @Column(nullable = false)
    private int currentForm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    @Column(nullable = false)
    private int salary;

    public double computeRating() {
        return switch (position) {
            case GOALKEEPER -> defensiveAbility * 0.35 + endurance * 0.25 + speed * 0.20
                    + currentForm * 0.10 + shootingAccuracy * 0.10;
            case DEFENDER   -> defensiveAbility * 0.35 + speed * 0.20 + endurance * 0.20
                    + shootingAccuracy * 0.15 + currentForm * 0.10;
            case FORWARD    -> shootingAccuracy * 0.35 + speed * 0.25 + endurance * 0.20
                    + currentForm * 0.10 + defensiveAbility * 0.10;
        };
    }
}