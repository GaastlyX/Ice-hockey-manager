-- Remove team affiliation from users; team.manager_id is the canonical link
ALTER TABLE users DROP COLUMN team_id;