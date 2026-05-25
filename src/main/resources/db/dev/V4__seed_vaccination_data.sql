INSERT INTO vaccination_records (
    id,
    vaccine_name,
    vaccination_date,
    next_due_date,
    doctor_name,
    notes,
    status,
    animal_id,
    created_at,
    updated_at
) VALUES
(
    'a5000000-0000-4000-8000-000000000001',
    'FMD',
    DATE '2025-11-15',
    DATE '2026-06-10',
    'Dr. Ahmed Khan',
    'Foot and mouth disease vaccine',
    'COMPLETED',
    'a3000000-0000-4000-8000-000000000001',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
),
(
    'a5000000-0000-4000-8000-000000000002',
    'Brucellosis',
    DATE '2025-08-20',
    DATE '2026-06-20',
    'Dr. Ahmed Khan',
    'Annual brucellosis booster due soon',
    'COMPLETED',
    'a3000000-0000-4000-8000-000000000001',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
),
(
    'a5000000-0000-4000-8000-000000000003',
    'HS',
    DATE '2025-09-10',
    DATE '2026-06-15',
    'Dr. Sara Malik',
    'Hemorrhagic septicemia vaccine for buffalo',
    'COMPLETED',
    'a3000000-0000-4000-8000-000000000002',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);
