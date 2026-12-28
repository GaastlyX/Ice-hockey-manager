-- Move player team membership: join table → FK column on players
ALTER TABLE players ADD COLUMN team_id UUID REFERENCES teams(id);

UPDATE players p
SET team_id = (
    SELECT tp.team_id
    FROM team_players tp
    WHERE tp.player_id = p.id
    LIMIT 1
);

DROP TABLE team_players;

-- Move league enrollment: join table → FK column on teams
ALTER TABLE teams ADD COLUMN league_id BIGINT REFERENCES leagues(id);

UPDATE teams t
SET league_id = (
    SELECT lt.league_id
    FROM league_teams lt
    WHERE lt.team_id = t.id
    LIMIT 1
);

DROP TABLE league_teams;

-- Redundant: matches already carry league_id directly
DROP TABLE league_matches;