# Entity-Relationship & Database Diagram - Transport Management System (TMS)

This document contains the complete database schema specification and Entity-Relationship Diagram (ERD) for the **Transport Management System (TMS)**, supporting both SQL Relational Schema (`schema.sql`) and NoSQL Firebase Cloud Firestore document collections.

---

## 1. Entity-Relationship Diagram (ERD)

```mermaid
erDiagram
    USERS ||--o{ VEHICLE_REQUESTS : "submits"
    USERS ||--o{ DRIVER_SCHEDULES : "manages"
    USERS ||--o{ APPROVAL_LOGS : "approves/rejects"
    
    VEHICLES ||--o{ VEHICLE_LOGS : "has logs"
    VEHICLES ||--o{ ROUTE_ASSIGNMENTS : "assigned to"
    VEHICLES ||--o{ VEHICLE_PASSES : "issued"
    VEHICLES ||--o| VEHICLE_SALES : "sold/disposed"
    
    DRIVERS ||--o{ DRIVER_SCHEDULES : "scheduled"
    DRIVERS ||--o{ DRIVER_OVERTIMES : "records overtime"
    DRIVERS ||--o{ ROUTE_ASSIGNMENTS : "drives on"
    
    ROUTES ||--o{ TRANSPORT_STOPS : "contains"
    ROUTES ||--o{ POINT_TIMES : "has timings"
    ROUTES ||--o{ ROUTE_ASSIGNMENTS : "used in"
    AREAS ||--o{ ROUTES : "groups"
    
    VEHICLE_REQUESTS ||--o{ APPROVAL_LOGS : "tracks approval history"
    VEHICLE_REQUESTS }|--|| VEHICLES : "allocates vehicle"
    VEHICLE_REQUESTS }|--|| DRIVERS : "allocates driver"
    
    BUDGETS ||--o{ EXPENDITURES : "funds"
    INVENTORY_ITEMS ||--o{ EXPENDITURES : "generates cost"
    VEHICLE_LOGS ||--o{ EXPENDITURES : "incurs maintenance cost"

    USERS {
        string user_id PK
        string full_name
        string email
        string password_hash
        string role "ADMIN | TO | CTC | VC | DRIVER | REQUESTER"
        string department
        string phone_number
        timestamp created_at
    }

    VEHICLES {
        string vehicle_id PK
        string registration_no UK
        string vehicle_type "BUS | VAN | CAR | AMBULANCE"
        string make_model
        int seating_capacity
        string engine_number
        string chassis_number
        string status "ACTIVE | MAINTENANCE | INACTIVE | SOLD"
        string bus_details
        timestamp registered_date
    }

    DRIVERS {
        string driver_id PK
        string full_name
        string cnic UK
        string license_number UK
        date license_expiry
        string phone_number
        string status "AVAILABLE | ON_DUTY | LEAVE"
    }

    ROUTES {
        string route_id PK
        string route_name
        string start_location
        string end_location
        decimal distance_km
        string area_id FK
        string status "ACTIVE | INACTIVE"
    }

    AREAS {
        string area_id PK
        string area_name
        string description
    }

    TRANSPORT_STOPS {
        string stop_id PK
        string route_id FK
        string stop_name
        int stop_order
        string gps_coordinates
    }

    POINT_TIMES {
        string point_id PK
        string route_id FK
        string point_name
        time departure_time
        time arrival_time
        string shift "MORNING | EVENING"
    }

    ROUTE_ASSIGNMENTS {
        string assignment_id PK
        string vehicle_id FK
        string driver_id FK
        string route_id FK
        string shift "MORNING | EVENING"
        date effective_date
        string status "ACTIVE | COMPLETED"
    }

    VEHICLE_LOGS {
        string log_id PK
        string vehicle_id FK
        string driver_id FK
        string log_type "FUEL | REPAIR | ENGINE_OIL | TYRES | BATTERY"
        decimal cost
        int odometer_reading
        decimal quantity
        boolean is_flagged
        string remarks
        timestamp log_date
    }

    VEHICLE_REQUESTS {
        string request_id PK
        string requester_id FK
        string purpose
        string destination
        boolean is_outside_multan
        date start_date
        date end_date
        string status "PENDING_TO | PENDING_CTC | PENDING_VC | APPROVED | REJECTED"
        string allocated_vehicle_id FK
        string allocated_driver_id FK
        timestamp created_at
    }

    APPROVAL_LOGS {
        string approval_id PK
        string request_id FK
        string approver_id FK
        string approver_role "TO | CTC | VC"
        string action "APPROVED | REJECTED"
        string remarks
        timestamp action_date
    }

    INVENTORY_ITEMS {
        string item_id PK
        string item_name
        string category
        int quantity
        decimal unit_price
        string status "USED | UNUSED"
        timestamp added_date
    }

    BUDGETS {
        string budget_id PK
        string fiscal_year
        decimal allocated_amount
        decimal remaining_amount
        string category
    }

    EXPENDITURES {
        string expenditure_id PK
        string budget_id FK
        string reference_type "LOG | INVENTORY | SALARY | OTHER"
        string reference_id
        decimal amount
        date expenditure_date
        string description
    }

    VEHICLE_PASSES {
        string pass_id PK
        string vehicle_id FK
        string pass_code UK
        date issue_date
        date expiry_date
        string status "VALID | EXPIRED | REVOKED"
    }

    VEHICLE_SALES {
        string sale_id PK
        string vehicle_id FK
        decimal sale_price
        string buyer_name
        date sale_date
        string remarks
    }
```

---

## 2. SQL Schema Mapping (`backend/db/schema.sql`)

```sql
-- Transport Management System Schema Definition

CREATE TABLE users (
    user_id VARCHAR(36) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) CHECK (role IN ('ADMIN', 'TO', 'CTC', 'VC', 'DRIVER', 'REQUESTER')),
    department VARCHAR(100),
    phone_number VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE vehicles (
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

CREATE TABLE drivers (
    driver_id VARCHAR(36) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    cnic VARCHAR(20) UNIQUE NOT NULL,
    license_number VARCHAR(50) UNIQUE NOT NULL,
    license_expiry DATE NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    status VARCHAR(20) DEFAULT 'AVAILABLE' CHECK (status IN ('AVAILABLE', 'ON_DUTY', 'LEAVE'))
);

CREATE TABLE vehicle_requests (
    request_id VARCHAR(36) PRIMARY KEY,
    requester_id VARCHAR(36) REFERENCES users(user_id),
    purpose TEXT NOT NULL,
    destination VARCHAR(150) NOT NULL,
    is_outside_multan BOOLEAN DEFAULT FALSE,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(30) DEFAULT 'PENDING_TO' CHECK (status IN ('PENDING_TO', 'PENDING_CTC', 'PENDING_VC', 'APPROVED', 'REJECTED')),
    allocated_vehicle_id VARCHAR(36) REFERENCES vehicles(vehicle_id),
    allocated_driver_id VARCHAR(36) REFERENCES drivers(driver_id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 3. Firebase Firestore NoSQL Collection Mapping

```
firestore/
├── users/ {userId}
│   ├── full_name, email, role, department, phone_number
├── vehicles/ {vehicleId}
│   ├── registration_no, vehicle_type, make_model, seating_capacity, status
├── drivers/ {driverId}
│   ├── full_name, cnic, license_number, status
├── routes/ {routeId}
│   ├── route_name, start_location, end_location, stops []
├── vehicle_logs/ {logId}
│   ├── vehicle_id, log_type, cost, odometer, is_flagged, log_date
├── vehicle_requests/ {requestId}
│   ├── requester_id, purpose, destination, is_outside_multan, status, approvals []
├── inventory/ {itemId}
│   ├── item_name, category, quantity, unit_price, status
└── budgets/ {budgetId}
    ├── fiscal_year, allocated_amount, expenditures []
```
