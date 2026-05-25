-- Sample seed data for local development and testing
-- Login: test@maweshi.com / password123

INSERT INTO users (
    id,
    name,
    phone_number,
    email,
    password,
    role,
    account_status,
    created_at,
    updated_at
) VALUES (
    'a1000000-0000-4000-8000-000000000001',
    'Usama Ali',
    '+923001234567',
    'test@maweshi.com',
    '$2a$10$R6ppjl2wVYMBL/ZubLJ9yuKXEZo9S6X8BJVaNJjNZaeFMi9K.BMWK',
    'USER',
    'ACTIVE',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO farms (
    id,
    name,
    location,
    owner_name,
    phone_number,
    description,
    farm_type,
    owner_id,
    created_at,
    updated_at
) VALUES (
    'a2000000-0000-4000-8000-000000000001',
    'Green Valley Farm',
    'Lahore, Punjab',
    'Usama Ali',
    '+923001234567',
    'Sample dairy and livestock farm for local testing',
    'MIXED',
    'a1000000-0000-4000-8000-000000000001',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO animals (
    id,
    name,
    tag_number,
    animal_type,
    breed,
    gender,
    date_of_birth,
    purchase_date,
    purchase_price,
    current_estimated_value,
    height,
    length,
    weight,
    color,
    image_url,
    status,
    pregnant,
    farm_id,
    created_at,
    updated_at
) VALUES
(
    'a3000000-0000-4000-8000-000000000001',
    'Gulabo',
    'CW-001',
    'COW',
    'Sahiwal',
    'FEMALE',
    DATE '2022-03-15',
    DATE '2022-06-01',
    85000.00,
    120000.00,
    140.50,
    160.00,
    450.00,
    'Brown',
    NULL,
    'ACTIVE',
    TRUE,
    'a2000000-0000-4000-8000-000000000001',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
),
(
    'a3000000-0000-4000-8000-000000000002',
    'Bhola',
    'BF-001',
    'BUFFALO',
    'Nili-Ravi',
    'MALE',
    DATE '2021-08-10',
    DATE '2021-11-20',
    95000.00,
    135000.00,
    145.00,
    170.00,
    520.00,
    'Black',
    NULL,
    'ACTIVE',
    FALSE,
    'a2000000-0000-4000-8000-000000000001',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
),
(
    'a3000000-0000-4000-8000-000000000003',
    'Mini',
    'GT-001',
    'GOAT',
    'Beetal',
    'FEMALE',
    DATE '2023-01-05',
    DATE '2023-03-12',
    15000.00,
    22000.00,
    75.00,
    90.00,
    45.00,
    'White',
    NULL,
    'ACTIVE',
    FALSE,
    'a2000000-0000-4000-8000-000000000001',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO animal_timeline (
    id,
    event_type,
    title,
    description,
    event_date,
    reference_id,
    animal_id,
    created_at,
    updated_at
) VALUES
(
    'a4000000-0000-4000-8000-000000000001',
    'ANIMAL_CREATED',
    'Animal registered',
    'Animal Gulabo (CW-001) was added to the farm',
    DATE '2022-06-01',
    'a3000000-0000-4000-8000-000000000001',
    'a3000000-0000-4000-8000-000000000001',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
),
(
    'a4000000-0000-4000-8000-000000000002',
    'ANIMAL_CREATED',
    'Animal registered',
    'Animal Bhola (BF-001) was added to the farm',
    DATE '2021-11-20',
    'a3000000-0000-4000-8000-000000000002',
    'a3000000-0000-4000-8000-000000000002',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
),
(
    'a4000000-0000-4000-8000-000000000003',
    'ANIMAL_CREATED',
    'Animal registered',
    'Animal Mini (GT-001) was added to the farm',
    DATE '2023-03-12',
    'a3000000-0000-4000-8000-000000000003',
    'a3000000-0000-4000-8000-000000000003',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);
