INSERT INTO users (id, email, password, first_name, last_name, role, created_at)
VALUES (gen_random_uuid(),
        'admin@example.com',
        '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
        'Admin',
        'Adminov',
        'ADMIN',
        NOW()) ON CONFLICT (email) DO NOTHING;