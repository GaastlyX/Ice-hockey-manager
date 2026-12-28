CREATE TABLE league_participation_history (
    id          UUID      PRIMARY KEY,
    team_id     UUID      NOT NULL,
    league_id   BIGINT    NOT NULL,
    finished_at TIMESTAMP NOT NULL,
    recorded_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_lph_team_id   ON league_participation_history(team_id);
CREATE INDEX idx_lph_league_id ON league_participation_history(league_id);
