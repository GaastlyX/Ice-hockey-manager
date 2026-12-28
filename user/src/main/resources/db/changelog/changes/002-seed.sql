-- All users share password "password" (BCrypt, 10 rounds)
INSERT INTO users (id, username, email, password_hash, role, team_id) VALUES
('40000000-0000-0000-0000-000000000001', 'admin',         'admin@icehockey.cz',  '$2a$10$wqU7uYbHeJk9yFudFx.q4e9lZpTBfax6EIk2cAXcVYW2j.3dnXatS', 'ADMIN',   NULL),
('40000000-0000-0000-0000-000000000002', 'manager_sparta',   'sparta@icehockey.cz',   '$2a$10$wqU7uYbHeJk9yFudFx.q4e9lZpTBfax6EIk2cAXcVYW2j.3dnXatS', 'MANAGER', '10000000-0000-0000-0000-000000000001'),
('40000000-0000-0000-0000-000000000003', 'manager_frolunda', 'frolunda@icehockey.cz', '$2a$10$wqU7uYbHeJk9yFudFx.q4e9lZpTBfax6EIk2cAXcVYW2j.3dnXatS', 'MANAGER', '10000000-0000-0000-0000-000000000002');