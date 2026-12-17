-- Initial Seed Data for TMS Database
INSERT INTO users (user_id, full_name, email, password_hash, role, department, phone_number)
VALUES ('admin-001', 'System Administrator', 'admin@bzu.edu.pk', '$2a$10$hashedpass', 'ADMIN', 'Transport Department', '+923000000000')
ON CONFLICT (email) DO NOTHING;

INSERT INTO vehicles (vehicle_id, registration_no, vehicle_type, make_model, seating_capacity, status)
VALUES ('v-001', 'MN-786-BUS', 'BUS', 'Hino Pak 2022', 52, 'ACTIVE')
ON CONFLICT (registration_no) DO NOTHING;
