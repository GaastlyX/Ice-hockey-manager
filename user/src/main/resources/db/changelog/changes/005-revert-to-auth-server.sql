-- Drop MUNI-specific identity, restore username + BCrypt password for the custom auth server
ALTER TABLE users DROP CONSTRAINT uk_users_muni_sub;
ALTER TABLE users DROP COLUMN muni_sub;

ALTER TABLE users ADD COLUMN username VARCHAR(255);
ALTER TABLE users ADD COLUMN password VARCHAR(255);

-- All seeded users get password "password" (BCrypt, 10 rounds)
UPDATE users SET username = 'admin',         password = '$2a$10$wqU7uYbHeJk9yFudFx.q4e9lZpTBfax6EIk2cAXcVYW2j.3dnXatS' WHERE id = '40000000-0000-0000-0000-000000000001';
UPDATE users SET username = 'manager_sparta',   password = '$2a$10$wqU7uYbHeJk9yFudFx.q4e9lZpTBfax6EIk2cAXcVYW2j.3dnXatS' WHERE id = '40000000-0000-0000-0000-000000000002';
UPDATE users SET username = 'manager_frolunda', password = '$2a$10$wqU7uYbHeJk9yFudFx.q4e9lZpTBfax6EIk2cAXcVYW2j.3dnXatS' WHERE id = '40000000-0000-0000-0000-000000000003';

ALTER TABLE users ALTER COLUMN username SET NOT NULL;
ALTER TABLE users ALTER COLUMN password SET NOT NULL;
ALTER TABLE users ADD CONSTRAINT uk_users_username UNIQUE (username);
