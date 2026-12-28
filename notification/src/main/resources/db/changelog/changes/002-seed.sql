-- Notifications for both managers
INSERT INTO notifications (id, recipient_id, type, message, status, created_at) VALUES
('70000000-0000-0000-0000-000000000001', '40000000-0000-0000-0000-000000000002', 'MATCH_RESULT',       'HC Sparta Praha won 3-1 against Frolunda HC',              'UNREAD', '2026-04-01 20:35:00'),
('70000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000002', 'MATCH_RESULT',       'HC Sparta Praha won 4-1 against Eisbaeren Berlin',         'UNREAD', '2026-04-10 20:35:00'),
('70000000-0000-0000-0000-000000000003', '40000000-0000-0000-0000-000000000002', 'TRANSFER_COMPLETED', 'Player Michal Repik has been transferred to HC Sparta Praha from Frolunda HC', 'READ', '2026-03-15 10:05:00'),
('70000000-0000-0000-0000-000000000004', '40000000-0000-0000-0000-000000000003', 'MATCH_RESULT',       'Frolunda HC lost 1-3 to HC Sparta Praha',                  'UNREAD', '2026-04-01 20:35:00'),
('70000000-0000-0000-0000-000000000005', '40000000-0000-0000-0000-000000000003', 'MATCH_RESULT',       'Frolunda HC won 4-2 against ZSC Lions',                    'READ',   '2026-04-08 20:35:00'),
('70000000-0000-0000-0000-000000000006', '40000000-0000-0000-0000-000000000003', 'PLAYER_RELEASED',    'Player Michal Repik has been released from Frolunda HC',   'READ',   '2026-03-15 10:05:00');