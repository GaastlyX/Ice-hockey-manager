package cz.muni.fi.pa165.icehockeymanager.history.repository;

public record TeamMatchStatsAggregate(
        long totalMatches,
        long wins,
        long losses,
        long draws,
        long goalsScored,
        long goalsConceded
) {}
