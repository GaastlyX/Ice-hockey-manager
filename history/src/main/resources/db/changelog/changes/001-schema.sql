CREATE TABLE team_match_history (
    id             UUID        PRIMARY KEY,
    team_id        UUID        NOT NULL,
    opponent_id    UUID        NOT NULL,
    league_id      BIGINT      NOT NULL,
    match_id       UUID        NOT NULL,
    goals_scored   INTEGER     NOT NULL,
    goals_conceded INTEGER     NOT NULL,
    result         VARCHAR(50) NOT NULL,
    was_home       BOOLEAN     NOT NULL,
    played_at      TIMESTAMP   NOT NULL,
    recorded_at    TIMESTAMP   NOT NULL
);

CREATE INDEX idx_tmh_team_id      ON team_match_history(team_id);
CREATE INDEX idx_tmh_team_league  ON team_match_history(team_id, league_id);
CREATE INDEX idx_tmh_team_opponent ON team_match_history(team_id, opponent_id);
CREATE INDEX idx_tmh_team_played_at ON team_match_history(team_id, played_at);

CREATE TABLE transfer_history (
    id             UUID      PRIMARY KEY,
    player_id      UUID      NOT NULL,
    from_team_id   UUID,
    to_team_id     UUID,
    transferred_at TIMESTAMP NOT NULL
);