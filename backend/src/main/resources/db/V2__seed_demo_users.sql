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
    '{bcrypt}$2a$10$uQRf6bDIgr3PR158vuMyo.X506sJVakoeOsgdetTWIhDRlOMQzf4q',
    'Administrador',
    'admin@medicalmanager.es',
    '00000000A',
    '600000000',
    'ADMIN',
    TRUE
)
ON CONFLICT (username) DO NOTHING;
