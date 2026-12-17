-- Transport Management System (TMS) SQL Schema
CREATE TABLE IF NOT EXISTS users (
    user_id VARCHAR(36) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) CHECK (role IN ('ADMIN', 'TO', 'CTC', 'VC', 'DRIVER', 'REQUESTER')),
    department VARCHAR(100),
    phone_number VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS vehicles (
    vehicle_id VARCHAR(36) PRIMARY KEY,
    registration_no VARCHAR(50) UNIQUE NOT NULL,
    vehicle_type VARCHAR(20) CHECK (vehicle_type IN ('BUS', 'VAN', 'CAR', 'AMBULANCE')),
    make_model VARCHAR(100) NOT NULL,
    seating_capacity INT NOT NULL,
    engine_number VARCHAR(100),
    chassis_number VARCHAR(100),
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'MAINTENANCE', 'INACTIVE', 'SOLD')),
    bus_details TEXT,
    registered_date DATE DEFAULT CURRENT_DATE
);

CREATE TABLE IF NOT EXISTS drivers (
    driver_id VARCHAR(36) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    cnic VARCHAR(20) UNIQUE NOT NULL,
    license_number VARCHAR(50) UNIQUE NOT NULL,
    license_expiry DATE NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    status VARCHAR(20) DEFAULT 'AVAILABLE' CHECK (status IN ('AVAILABLE', 'ON_DUTY', 'LEAVE'))
);

CREATE TABLE IF NOT EXISTS routes (
    route_id VARCHAR(36) PRIMARY KEY,
    route_name VARCHAR(100) NOT NULL,
    start_location VARCHAR(100),
    end_location VARCHAR(100),
    distance_km DECIMAL(8,2)
);

CREATE TABLE IF NOT EXISTS vehicle_logs (
    log_id VARCHAR(36) PRIMARY KEY,
    vehicle_id VARCHAR(36) REFERENCES vehicles(vehicle_id),
    log_type VARCHAR(20) CHECK (log_type IN ('FUEL', 'REPAIR', 'ENGINE_OIL', 'TYRES', 'BATTERY')),
    cost DECIMAL(10,2),
    odometer_reading INT,
    is_flagged BOOLEAN DEFAULT FALSE,
    remarks TEXT,
    log_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS vehicle_requests (
    request_id VARCHAR(36) PRIMARY KEY,
    requester_id VARCHAR(36) REFERENCES users(user_id),
    purpose TEXT NOT NULL,
    destination VARCHAR(150) NOT NULL,
    is_outside_multan BOOLEAN DEFAULT FALSE,
    status VARCHAR(30) DEFAULT 'PENDING_TO' CHECK (status IN ('PENDING_TO', 'PENDING_CTC', 'PENDING_VC', 'APPROVED', 'REJECTED')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
