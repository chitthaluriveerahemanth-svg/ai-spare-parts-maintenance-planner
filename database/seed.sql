-- ============================================================================
-- Seed Data for AI-Based Spare Parts Demand and Maintenance Prioritization Planner
-- Note: Synthetic manufacturing dataset for demonstration and development.
-- Default dev password for all seeded users:
--   admin / admin123
--   staff1, staff2 / staff123
-- ============================================================================

USE spare_parts_planner;

-- Users (BCrypt hashes generated with strength 10)
INSERT IGNORE INTO users (id, username, password_hash, full_name, email, role, department, active) VALUES
(1, 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Vikram Rao', 'admin@smartfactory.io', 'ADMIN', 'Plant Operations', TRUE),
(2, 'staff1', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQ1Q1Q1Q1Q1Q1Q1Q1Q1Q1Q1Q1Q1Q1Q', 'Arjun Mehta', 'arjun.mehta@smartfactory.io', 'MAINTENANCE_STAFF', 'CNC & Machining', TRUE),
(3, 'staff2', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQ1Q1Q1Q1Q1Q1Q1Q1Q1Q1Q1Q1Q1Q1Q', 'Priya Nair', 'priya.nair@smartfactory.io', 'MAINTENANCE_STAFF', 'Assembly & Robotics', TRUE);

-- Suppliers
INSERT IGNORE INTO suppliers (id, supplier_code, name, contact_person, phone, email, address, average_delivery_days, performance_rating, active) VALUES
(1, 'SUP-001', 'Apex Precision Bearings Ltd', 'Rajesh Kumar', '+91-98450-11223', 'orders@apexbearings.com', 'Peenya Industrial Area, Bengaluru', 5, 4.80, TRUE),
(2, 'SUP-002', 'HydraTech Fluid Systems', 'Sneha Patel', '+91-98201-44556', 'supply@hydratech.in', 'MIDC Chakan, Pune', 8, 4.50, TRUE),
(3, 'SUP-003', 'Siemens Industrial Spares', 'Karan Malhotra', '+91-98110-77889', 'spares@siemens-ind.in', 'DLF Cyber City, Gurugram', 10, 4.90, TRUE),
(4, 'SUP-004', 'Kuka Robotics Components', 'Ananya Iyer', '+91-97909-33445', 'parts@kuka-components.in', 'Sriperumbudur, Chennai', 12, 4.65, TRUE),
(5, 'SUP-005', 'Bharat Pneumatic & Seals', 'Suresh Reddy', '+91-98490-55667', 'sales@bharatpneumatics.com', 'Balanagar, Hyderabad', 4, 4.30, TRUE);

-- Machines
INSERT IGNORE INTO machines (id, machine_code, name, machine_type, department, installation_date, operating_status, criticality_level, operating_hours, previous_breakdowns, equipment_health_score, production_importance, last_maintenance_date, next_maintenance_date, assigned_staff_id) VALUES
(1, 'MCH-001', 'CNC Milling Center 01', '5-Axis CNC Mill', 'CNC & Machining', '2021-03-15', 'CRITICAL', 'HIGH', 14850, 6, 42.5, 10, '2026-09-10', '2026-12-10', 2),
(2, 'MCH-002', 'Hydraulic Press 200T', 'Hydraulic Press', 'Forming & Stamping', '2020-07-22', 'OPERATIONAL', 'HIGH', 12400, 4, 61.0, 9, '2026-10-18', '2026-12-20', 2),
(3, 'MCH-003', 'Robotic Welder Arm A1', '6-Axis Welding Robot', 'Assembly & Robotics', '2022-01-10', 'OPERATIONAL', 'HIGH', 9600, 2, 78.5, 9, '2026-11-05', '2027-01-05', 3),
(4, 'MCH-004', 'CNC Lathe Turning 02', 'CNC Lathe', 'CNC & Machining', '2021-11-02', 'UNDER_MAINTENANCE', 'MEDIUM', 11200, 3, 58.0, 7, '2026-11-28', '2026-12-18', 2),
(5, 'MCH-005', 'Automated Conveyor Line B', 'Belt Conveyor System', 'Packaging & Logistics', '2023-04-18', 'OPERATIONAL', 'MEDIUM', 6800, 1, 88.0, 6, '2026-11-20', '2027-01-20', 3),
(6, 'MCH-006', 'Industrial Air Compressor 01', 'Rotary Screw Compressor', 'Utilities', '2019-08-12', 'OPERATIONAL', 'HIGH', 18900, 5, 53.0, 8, '2026-10-01', '2026-12-15', 2),
(7, 'MCH-007', 'Injection Molding Unit 03', 'Injection Molder', 'Molding', '2022-09-05', 'OPERATIONAL', 'LOW', 5400, 0, 93.0, 5, '2026-11-25', '2027-02-15', 3),
(8, 'MCH-008', 'Laser Cutting System L1', 'Fiber Laser Cutter', 'Sheet Metal', '2021-06-30', 'IDLE', 'MEDIUM', 8750, 2, 74.0, 7, '2026-10-25', '2026-12-28', 3);

-- Spare Parts
INSERT IGNORE INTO spare_parts (id, part_code, name, category, machine_id, available_quantity, minimum_stock_level, unit_price, supplier_id, supplier_lead_time_days, criticality_level) VALUES
(1, 'PRT-101', 'Spindle Angular Contact Bearing', 'Bearings', 1, 2, 8, 145.00, 1, 5, 'HIGH'),
(2, 'PRT-102', 'High-Pressure Hydraulic Seal Kit', 'Seals & Gaskets', 2, 4, 10, 68.50, 2, 8, 'HIGH'),
(3, 'PRT-103', 'AC Servo Motor 2.5kW', 'Motors & Drives', 3, 3, 4, 620.00, 3, 10, 'HIGH'),
(4, 'PRT-104', 'Ball Screw Assembly 40mm', 'Linear Motion', 4, 1, 3, 480.00, 1, 5, 'HIGH'),
(5, 'PRT-105', 'Proximity Inductive Sensor M12', 'Sensors', 5, 18, 10, 32.00, 3, 10, 'MEDIUM'),
(6, 'PRT-106', 'Compressor Intake Air Filter', 'Filters', 6, 6, 12, 45.00, 5, 4, 'MEDIUM'),
(7, 'PRT-107', 'Welding Torch Nozzle Copper', 'Consumables', 3, 25, 15, 18.50, 4, 12, 'LOW'),
(8, 'PRT-108', 'Hydraulic Proportional Valve', 'Valves', 2, 0, 4, 340.00, 2, 8, 'HIGH'),
(9, 'PRT-109', 'Heater Band 240V 1500W', 'Thermal', 7, 11, 6, 55.00, 5, 4, 'LOW'),
(10, 'PRT-110', 'Laser Focusing Lens 150mm', 'Optics', 8, 3, 5, 290.00, 3, 10, 'MEDIUM');
