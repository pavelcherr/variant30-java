-- Справочники статусов (идемпотентно)
INSERT INTO world_statuses (code, title, sort_order) VALUES
    ('ACTIVE',   'Работает',   1),
    ('MAINTENANCE', 'На техобслуживании', 2)
ON CONFLICT (code) DO NOTHING;

INSERT INTO character_statuses (code, title, sort_order) VALUES
    ('ACTIVE',  'Активен',  1),
    ('BLOCKED', 'Заблокирован', 2)
ON CONFLICT (code) DO NOTHING;

INSERT INTO session_statuses (code, title, sort_order) VALUES
    ('ACTIVE',    'Активна',    1),
    ('FINISHED',  'Завершена',  2),
    ('INTERRUPTED', 'Прервана модератором', 3)
ON CONFLICT (code) DO NOTHING;

-- Игровые миры (идемпотентно)
INSERT INTO game_worlds (id, name, region, capacity, access_type, exp_multiplier, status_code) VALUES
    ('11111111-1111-4111-8111-111111111101', 'Aethelgard-EU1', 'EU', 1000, 'FREE',  1.00, 'ACTIVE'),
    ('11111111-1111-4111-8111-111111111102', 'Valhalla-VIP',   'EU',  500, 'PREMIUM', 2.50, 'ACTIVE'),
    ('11111111-1111-4111-8111-111111111103', 'Midgard-RU1',    'RU',  800, 'FREE',  1.20, 'MAINTENANCE')
ON CONFLICT (name) DO NOTHING;

-- Учётные записи (идемпотентно)
-- пароли: Admin123!, Mod123!, Player123!, Player123!
INSERT INTO accounts (id, email, password_hash, full_name, role, email_confirmed, is_logged_in, is_blocked) VALUES
    ('44444444-4444-4444-8444-444444444401', 'admin@playverse.example',
     '$2a$10$KATbXvD9Q2GihnOAtKbTiO6GpuVBa5KT7jNtGkyog3sL81wJVj0au',
     'Дударёнок Александр', 'ADMIN', true, false, false),
    ('44444444-4444-4444-8444-444444444402', 'mod@playverse.example',
     '$2a$10$72yHIXKLGpRWvm73wHkAM./KJF3haKt02AtrDkxZskBZW6FCXxTyK',
     'Модератор Алексей', 'MODERATOR', true, false, false),
    ('44444444-4444-4444-8444-444444444403', 'player1@playverse.example',
     '$2a$10$SCnhA4KUKaa6pERwE7g/Z.8z2x86CZBDM6vw/VxfkRxtziTDjduAa',
     'ShadowHunter', 'USER', true, true, false),
    ('44444444-4444-4444-8444-444444444404', 'player2@playverse.example',
     '$2a$10$9yYAL6rDlb1/fhQvBnh73uvUrpz6X7oft56gR7raREg89vVc.lu0S',
     'DragonSlayer', 'USER', true, false, false)
ON CONFLICT (email) DO NOTHING;

-- Персонажи (идемпотентно)
INSERT INTO characters (id, user_id, world_id, nickname, class_name, level, experience, status_code) VALUES
    ('22222222-2222-4222-8222-222222222201', '44444444-4444-4444-8444-444444444403', '11111111-1111-4111-8111-111111111101', 'Arthas', 'Паладин', 3, 2450, 'ACTIVE'),
    ('22222222-2222-4222-8222-222222222202', '44444444-4444-4444-8444-444444444404', '11111111-1111-4111-8111-111111111102', 'Sylvanas', 'Лучник', 5, 4800, 'ACTIVE'),
    ('22222222-2222-4222-8222-222222222203', '44444444-4444-4444-8444-444444444404', '11111111-1111-4111-8111-111111111101', 'Guldan', 'Чернокнижник', 1, 150, 'BLOCKED')
ON CONFLICT (nickname) DO NOTHING;

-- Игровые сессии (идемпотентно)
INSERT INTO game_sessions (id, user_id, character_id, world_id, started_at, ended_at, duration_minutes, earned_exp, status_code) VALUES
    ('33333333-3333-4333-8333-333333333301', '44444444-4444-4444-8444-444444444404',
     '22222222-2222-4222-8222-222222222202', '11111111-1111-4111-8111-111111111102',
     '2026-03-01 18:00:00+03', '2026-03-01 20:00:00+03', 120, 300, 'FINISHED'),
    ('33333333-3333-4333-8333-333333333302', '44444444-4444-4444-8444-444444444403',
     '22222222-2222-4222-8222-222222222201', '11111111-1111-4111-8111-111111111101',
     '2026-03-10 21:15:00+03', NULL, NULL, NULL, 'ACTIVE')
ON CONFLICT (id) DO NOTHING;
