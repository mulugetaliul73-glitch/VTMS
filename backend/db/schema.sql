-- Transport Management System (TMS) Database Schema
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
