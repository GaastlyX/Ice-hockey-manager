ALTER TABLE users DROP COLUMN username;
ALTER TABLE users DROP COLUMN password_hash;
ALTER TABLE users ADD COLUMN muni_sub VARCHAR(255);
UPDATE users SET muni_sub = 'admin@muni.cz'   WHERE id = '40000000-0000-0000-0000-000000000001';
UPDATE users SET muni_sub = 'lions@muni.cz'   WHERE id = '40000000-0000-0000-0000-000000000002';
UPDATE users SET muni_sub = 'bears@muni.cz'   WHERE id = '40000000-0000-0000-0000-000000000003';
ALTER TABLE users ALTER COLUMN muni_sub SET NOT NULL;
ALTER TABLE users ADD CONSTRAINT uk_users_muni_sub UNIQUE (muni_sub);
