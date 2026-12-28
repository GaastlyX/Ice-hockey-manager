CREATE TABLE player_match_history (
    id              UUID        PRIMARY KEY,
    player_id       UUID        NOT NULL,
    team_id         UUID        NOT NULL,
    match_id        UUID        NOT NULL,
    goals           INTEGER     NOT NULL,
    assists         INTEGER     NOT NULL,
    played_at       TIMESTAMP   NOT NULL,
    recorded_at     TIMESTAMP   NOT NULL
);

CREATE INDEX idx_pmh_player_id ON player_match_history(player_id);
CREATE INDEX idx_pmh_match_id  ON player_match_history(match_id);
