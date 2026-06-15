INSERT INTO user_account (
    username,
    password,
    full_name,
    email,
    document_number,
    phone_number,
    role,
    enabled
) VALUES (
    'admin',
    '{bcrypt}$2a$10$6KhMdvahO1BJFJxe3/O2zOUnyWNUZ5NSnwZuilZpiqLEEu4nIBfMy',
    'Administrador',
    'admin@medicalmanager.es',
    '00000000A',
    '600000000',
    'ADMIN',
    TRUE
)
ON CONFLICT (username) DO NOTHING;
