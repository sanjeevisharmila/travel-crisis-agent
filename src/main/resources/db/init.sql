-- 1. Master Trips Table
CREATE TABLE IF NOT EXISTS trips (
    trip_id VARCHAR(36) PRIMARY KEY,
    passenger_name VARCHAR(100) NOT NULL,
    passenger_email VARCHAR(150) NOT NULL,
    hotel_email VARCHAR(150),
    airline_name VARCHAR(100),
    leg1_flight VARCHAR(20),
    leg1_origin VARCHAR(10),
    leg1_destination VARCHAR(10),
    leg1_scheduled_arrival TIMESTAMP,
    leg2_flight VARCHAR(20),
    leg2_destination VARCHAR(10),
    leg2_scheduled_departure TIMESTAMP,
    ticket_type VARCHAR(50),
    status VARCHAR(30) NOT NULL,
    confirmed_new_flight VARCHAR(20),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Airline Policies Rulebook Table
CREATE TABLE IF NOT EXISTS airline_policies (
    id BIGSERIAL PRIMARY KEY,
    airline_name VARCHAR(100) NOT NULL,
    ticket_type VARCHAR(50) NOT NULL,
    min_delay_minutes INT NOT NULL,
    free_rebooking BOOLEAN NOT NULL,
    meal_voucher_amount_inr INT NOT NULL,
    policy_description TEXT
);

-- 3. AI Decision & User Approval Audit Log Table
CREATE TABLE IF NOT EXISTS crisis_audit_logs (
    id BIGSERIAL PRIMARY KEY,
    trip_id VARCHAR(36) NOT NULL,
    detected_delay_minutes INT NOT NULL,
    flight_finder_output_json TEXT,
    policy_agent_output_json TEXT,
    concierge_proposal_json TEXT,
    user_approved BOOLEAN DEFAULT FALSE,
    approved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);


-- Seed Sample Airline Policies (only if not already inserted)
INSERT INTO airline_policies (airline_name, ticket_type, min_delay_minutes, free_rebooking, meal_voucher_amount_inr, policy_description)
SELECT 'Air India', 'Flexi-Economy', 60, TRUE, 1500, 'Delays >= 60 mins on Flexi-Economy qualify for ₹0 rebooking on any same-day Air India flight plus a ₹1,500 terminal meal voucher.'
WHERE NOT EXISTS (
    SELECT 1 FROM airline_policies WHERE airline_name = 'Air India' AND ticket_type = 'Flexi-Economy'
);

INSERT INTO airline_policies (airline_name, ticket_type, min_delay_minutes, free_rebooking, meal_voucher_amount_inr, policy_description)
SELECT 'IndiGo', 'Saver-Economy', 120, FALSE, 500, 'Delays >= 120 mins qualify for a ₹500 refreshment voucher; standard fare difference applies for rebooking.'
WHERE NOT EXISTS (
    SELECT 1 FROM airline_policies WHERE airline_name = 'IndiGo' AND ticket_type = 'Saver-Economy'
);

-- Seed Sample Trips for Immediate Testing (ignore if trip_id already exists)
INSERT INTO trips (
    trip_id, passenger_name, passenger_email, hotel_email, airline_name,
    leg1_flight, leg1_origin, leg1_destination, leg1_scheduled_arrival,
    leg2_flight, leg2_destination, leg2_scheduled_departure,
    ticket_type, status, updated_at
)
VALUES
    (
        'TRIP_101', 'Priya', 'priya@example.com', 'reservations@grandlondonhotel.com', 'Air India',
        'AI-505', 'BLR', 'DEL', '2026-12-06 16:30:00',
        'AI-111', 'LHR', '2026-12-06 18:00:00',
        'Flexi-Economy', 'MONITORING', CURRENT_TIMESTAMP
    ),
    (
        'TRIP_102', 'Ananya', 'ananya@example.com', 'frontdesk@marinabaysuites.com', 'IndiGo',
        '6E-204', 'HYD', 'BLR', '2026-12-06 14:00:00',
        '6E-51', 'SIN', '2026-12-06 15:15:00',
        'Saver-Economy', 'MONITORING', CURRENT_TIMESTAMP
    )
ON CONFLICT (trip_id) DO NOTHING;

ALTER TABLE trips
    ADD COLUMN IF NOT EXISTS final_destination VARCHAR(255),
    ADD COLUMN IF NOT EXISTS last_mile_distance_km INT,
    ADD COLUMN IF NOT EXISTS must_arrive_by TIMESTAMP,
    ADD COLUMN IF NOT EXISTS travel_preference VARCHAR(20) DEFAULT 'FASTEST';

-- Sample row for quick testing
UPDATE trips
SET final_destination = 'Whitefield, Bengaluru',
    last_mile_distance_km = 42,
    must_arrive_by = '2026-12-31 23:30:00',
    travel_preference = 'FASTEST'
WHERE trip_id = 'TRIP_102';