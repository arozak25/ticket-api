CREATE TABLE concerts (
    id BIGINT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    city VARCHAR(120) NOT NULL,
    venue VARCHAR(200) NOT NULL,
    concert_start_at TIMESTAMP(6) NOT NULL,
    sales_start_at TIMESTAMP(6) NOT NULL,
    sales_end_at TIMESTAMP(6) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL
);

CREATE INDEX idx_concerts_city_start ON concerts (city, concert_start_at);

CREATE TABLE ticket_types (
    id BIGINT PRIMARY KEY,
    concert_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_ticket_types_concert FOREIGN KEY (concert_id) REFERENCES concerts (id)
);

CREATE INDEX idx_ticket_types_concert ON ticket_types (concert_id);

CREATE TABLE concert_inventory (
    concert_id BIGINT NOT NULL,
    ticket_type_id BIGINT NOT NULL,
    remaining INT NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (concert_id, ticket_type_id),
    CONSTRAINT fk_inventory_concert FOREIGN KEY (concert_id) REFERENCES concerts (id),
    CONSTRAINT fk_inventory_ticket_type FOREIGN KEY (ticket_type_id) REFERENCES ticket_types (id)
);

CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    concert_id BIGINT NOT NULL,
    ticket_type_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    status VARCHAR(32) NOT NULL,
    idempotency_key VARCHAR(255) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT uk_bookings_idempotency UNIQUE (idempotency_key),
    CONSTRAINT fk_bookings_concert FOREIGN KEY (concert_id) REFERENCES concerts (id),
    CONSTRAINT fk_bookings_ticket_type FOREIGN KEY (ticket_type_id) REFERENCES ticket_types (id)
);

CREATE INDEX idx_bookings_concert_created ON bookings (concert_id, created_at);

CREATE TABLE booking_requests (
    idempotency_key VARCHAR(255) PRIMARY KEY,
    request_hash VARCHAR(64) NOT NULL,
    booking_id BIGINT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_booking_requests_booking FOREIGN KEY (booking_id) REFERENCES bookings (id)
);

CREATE INDEX idx_booking_requests_booking ON booking_requests (booking_id);
