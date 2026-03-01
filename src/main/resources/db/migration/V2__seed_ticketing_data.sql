INSERT INTO concerts (
    id, name, city, venue, concert_start_at, sales_start_at, sales_end_at, created_at, updated_at
) VALUES
    (
        1,
        'Jakarta Jazz Night',
        'Jakarta',
        'City Arena',
        '2026-06-10 19:00:00',
        '2025-01-01 00:00:00',
        '2099-12-31 23:59:59',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        2,
        'Bandung Rock Fest',
        'Bandung',
        'West Hall',
        '2026-07-20 20:00:00',
        '2099-01-01 10:00:00',
        '2099-01-01 10:20:00',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        3,
        'Surabaya Symphony',
        'Surabaya',
        'Grand Theatre',
        '2026-08-15 18:30:00',
        '2024-01-01 09:00:00',
        '2024-01-01 09:20:00',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );

INSERT INTO ticket_types (id, concert_id, name, price, created_at, updated_at) VALUES
    (1, 1, 'Regular', 50.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (2, 1, 'VIP', 120.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (3, 2, 'Festival', 75.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    (4, 3, 'Orchestra', 90.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO concert_inventory (concert_id, ticket_type_id, remaining, updated_at) VALUES
    (1, 1, 10000, CURRENT_TIMESTAMP),
    (1, 2, 500, CURRENT_TIMESTAMP),
    (2, 3, 2000, CURRENT_TIMESTAMP),
    (3, 4, 1500, CURRENT_TIMESTAMP);
