package cz.muni.fi.pa165.icehockeymanager.core.controller.seed;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;

@RestController
@RequestMapping("/api/test/seed")
@Tag(name = "Seed", description = "Dev seed data management")
public class SeedResetController {

    private final JdbcTemplate jdbc;
    private final DataSource dataSource;

    @Autowired
    public SeedResetController(JdbcTemplate jdbc, DataSource dataSource) {
        this.jdbc = jdbc;
        this.dataSource = dataSource;
    }

    @Operation(summary = "Clear all data and re-apply seed (002-seed changeset)")
    @PostMapping("/reset")
    public String reset() throws Exception {
        jdbc.execute("SET REFERENTIAL_INTEGRITY FALSE");
        jdbc.execute("DELETE FROM league_matches");
        jdbc.execute("DELETE FROM league_teams");
        jdbc.execute("DELETE FROM team_players");
        jdbc.execute("DELETE FROM matches");
        jdbc.execute("DELETE FROM leagues");
        jdbc.execute("DELETE FROM teams");
        jdbc.execute("DELETE FROM players");
        jdbc.execute("SET REFERENTIAL_INTEGRITY TRUE");

        jdbc.execute("DELETE FROM DATABASECHANGELOG WHERE ID = '002-seed'");

        try (Connection conn = dataSource.getConnection()) {
            Database db = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(conn));
            try (Liquibase liquibase = new Liquibase(
                    "db/changelog/db.changelog-master.yaml",
                    new ClassLoaderResourceAccessor(), db)) {
                liquibase.update(new Contexts(), new LabelExpression());
            }
        }

        return "Core seed data reset successfully";
    }
}