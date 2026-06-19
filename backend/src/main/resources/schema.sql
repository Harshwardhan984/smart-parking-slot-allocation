-- Smart Parking System Schema (PostgreSQL)

CREATE TABLE IF NOT EXISTS admins (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS parking_areas (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    total_floors INT DEFAULT 1,
    grid_rows INT NOT NULL,
    grid_cols INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS gates (
    id BIGSERIAL PRIMARY KEY,
    parking_area_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    gate_type VARCHAR(10) DEFAULT 'BOTH' CHECK (gate_type IN ('ENTRY','EXIT','BOTH')),
    grid_row INT NOT NULL,
    grid_col INT NOT NULL,
    floor INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (parking_area_id) REFERENCES parking_areas(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS lifts (
    id BIGSERIAL PRIMARY KEY,
    parking_area_id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    grid_row INT NOT NULL,
    grid_col INT NOT NULL,
    serves_floors VARCHAR(100) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (parking_area_id) REFERENCES parking_areas(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS parking_slots (
    id BIGSERIAL PRIMARY KEY,
    parking_area_id BIGINT NOT NULL,
    slot_number VARCHAR(20) NOT NULL,
    floor INT DEFAULT 0,
    grid_row INT NOT NULL,
    grid_col INT NOT NULL,
    slot_type VARCHAR(20) DEFAULT 'STANDARD' CHECK (slot_type IN ('STANDARD','COMPACT','HANDICAP','EV','VIP')),
    status VARCHAR(20) DEFAULT 'AVAILABLE' CHECK (status IN ('AVAILABLE','OCCUPIED','RESERVED','MAINTENANCE')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (parking_area_id) REFERENCES parking_areas(id) ON DELETE CASCADE,
    UNIQUE (parking_area_id, slot_number, floor)
);

CREATE TABLE IF NOT EXISTS bookings (
    id BIGSERIAL PRIMARY KEY,
    slot_id BIGINT NOT NULL,
    parking_area_id BIGINT NOT NULL,
    vehicle_number VARCHAR(20),
    entry_gate_id BIGINT,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    duration_minutes INT NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','COMPLETED','CANCELLED')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (slot_id) REFERENCES parking_slots(id),
    FOREIGN KEY (parking_area_id) REFERENCES parking_areas(id),
    FOREIGN KEY (entry_gate_id) REFERENCES gates(id)
);

CREATE TABLE IF NOT EXISTS area_obstacles (
    id BIGSERIAL PRIMARY KEY,
    parking_area_id BIGINT NOT NULL,
    obstacle_type VARCHAR(30) NOT NULL CHECK (obstacle_type IN ('WALL','PILLAR','STAIRS','WALKWAY','EXIT_SIGN','RESTROOM','CASHIER')),
    grid_row INT NOT NULL,
    grid_col INT NOT NULL,
    floor INT DEFAULT 0,
    label VARCHAR(50),
    FOREIGN KEY (parking_area_id) REFERENCES parking_areas(id) ON DELETE CASCADE
);

-- Trigger to auto-update updated_at on parking_areas
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

DROP TRIGGER IF EXISTS update_parking_areas_updated_at ON parking_areas;
CREATE TRIGGER update_parking_areas_updated_at
    BEFORE UPDATE ON parking_areas
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
