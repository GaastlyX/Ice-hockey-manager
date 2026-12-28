package cz.muni.fi.pa165.icehockeymanager.core.domain.league;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeagueSettings {

    private Integer salaryCap;
    private Integer minRosterSize;
    private Integer maxRosterSize;

    private LocalDate transferWindowStart;
    private LocalDate transferWindowEnd;
}
