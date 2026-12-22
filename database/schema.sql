-- ============================================================================
-- AI-Based Spare Parts Demand and Maintenance Prioritization Planner
-- MySQL 8.0 Database Schema (11 Tables)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS spare_parts_planner
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE spare_parts_planner;

-- 1. users
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    role ENUM('ADMIN', 'MAINTENANCE_STAFF') NOT NULL,
    department VARCHAR(80),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. suppliers
CREATE TABLE IF NOT EXISTS suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    contact_person VARCHAR(100),
    phone VARCHAR(40),
    email VARCHAR(120),
    address VARCHAR(255),
    average_delivery_days INT NOT NULL DEFAULT 7,
    performance_rating DECIMAL(3,2) NOT NULL DEFAULT 4.50,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. machines
CREATE TABLE IF NOT EXISTS machines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    machine_code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    machine_type VARCHAR(80) NOT NULL,
    department VARCHAR(80) NOT NULL,
    installation_date DATE NOT NULL,
    operating_status ENUM('OPERATIONAL', 'UNDER_MAINTENANCE', 'IDLE', 'CRITICAL') NOT NULL DEFAULT 'OPERATIONAL',
    criticality_level ENUM('HIGH', 'MEDIUM', 'LOW') NOT NULL DEFAULT 'MEDIUM',
    operating_hours DOUBLE NOT NULL DEFAULT 0.0,
    previous_breakdowns INT NOT NULL DEFAULT 0,
    equipment_health_score DOUBLE NOT NULL DEFAULT 85.0,
    production_importance INT NOT NULL DEFAULT 5,
    last_maintenance_date DATE,
    next_maintenance_date DATE,
    assigned_staff_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_machines_staff FOREIGN KEY (assigned_staff_id) REFERENCES users(id) ON DELETE SET NULL
);

-- 4. spare_parts
CREATE TABLE IF NOT EXISTS spare_parts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    part_code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    category VARCHAR(80) NOT NULL,
    machine_id BIGINT,
    available_quantity INT NOT NULL DEFAULT 0,
    minimum_stock_level INT NOT NULL DEFAULT 5,
    unit_price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    supplier_id BIGINT,
    supplier_lead_time_days INT NOT NULL DEFAULT 7,
    criticality_level ENUM('HIGH', 'MEDIUM', 'LOW') NOT NULL DEFAULT 'MEDIUM',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_parts_machine FOREIGN KEY (machine_id) REFERENCES machines(id) ON DELETE SET NULL,
    CONSTRAINT fk_parts_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE SET NULL
);

-- 5. inventory_transactions
CREATE TABLE IF NOT EXISTS inventory_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    spare_part_id BIGINT NOT NULL,
    transaction_type ENUM('RESTOCK', 'CONSUMPTION', 'ADJUSTMENT') NOT NULL,
    quantity_change INT NOT NULL,
    previous_quantity INT NOT NULL,
    new_quantity INT NOT NULL,
    reference_note VARCHAR(255),
    performed_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_tx_part FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id) ON DELETE CASCADE,
    CONSTRAINT fk_inv_tx_user FOREIGN KEY (performed_by) REFERENCES users(id) ON DELETE SET NULL
);

-- 6. maintenance_records
CREATE TABLE IF NOT EXISTS maintenance_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    machine_id BIGINT NOT NULL,
    maintenance_type ENUM('PREVENTIVE', 'CORRECTIVE', 'PREDICTIVE', 'EMERGENCY') NOT NULL,
    description TEXT NOT NULL,
    performed_by BIGINT,
    maintenance_date DATE NOT NULL,
    downtime_hours DOUBLE NOT NULL DEFAULT 0.0,
    cost DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    parts_used_summary VARCHAR(255),
    status ENUM('COMPLETED', 'IN_PROGRESS', 'SCHEDULED') NOT NULL DEFAULT 'COMPLETED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_maint_rec_machine FOREIGN KEY (machine_id) REFERENCES machines(id) ON DELETE CASCADE,
    CONSTRAINT fk_maint_rec_user FOREIGN KEY (performed_by) REFERENCES users(id) ON DELETE SET NULL
);

-- 7. work_orders
CREATE TABLE IF NOT EXISTS work_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    work_order_code VARCHAR(30) NOT NULL UNIQUE,
    machine_id BIGINT NOT NULL,
    maintenance_type ENUM('PREVENTIVE', 'CORRECTIVE', 'PREDICTIVE', 'EMERGENCY') NOT NULL,
    problem_description TEXT NOT NULL,
    priority ENUM('CRITICAL', 'HIGH', 'MEDIUM', 'LOW') NOT NULL DEFAULT 'MEDIUM',
    assigned_technician_id BIGINT,
    spare_part_id BIGINT,
    spare_parts_required_qty INT NOT NULL DEFAULT 0,
    work_order_date DATE NOT NULL,
    due_date DATE NOT NULL,
    status ENUM('PENDING', 'IN_PROGRESS', 'COMPLETED') NOT NULL DEFAULT 'PENDING',
    completed_at TIMESTAMP NULL,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wo_machine FOREIGN KEY (machine_id) REFERENCES machines(id) ON DELETE CASCADE,
    CONSTRAINT fk_wo_tech FOREIGN KEY (assigned_technician_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_wo_part FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id) ON DELETE SET NULL
);

-- 8. demand_history
CREATE TABLE IF NOT EXISTS demand_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    spare_part_id BIGINT NOT NULL,
    record_month VARCHAR(7) NOT NULL, -- YYYY-MM
    previous_consumption INT NOT NULL,
    monthly_demand INT NOT NULL,
    maintenance_frequency INT NOT NULL,
    machine_usage_hours DOUBLE NOT NULL,
    production_schedule_level DOUBLE NOT NULL,
    seasonal_index DOUBLE NOT NULL DEFAULT 1.0,
    supplier_lead_time_days INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dh_part FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id) ON DELETE CASCADE
);

-- 9. demand_predictions
CREATE TABLE IF NOT EXISTS demand_predictions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    spare_part_id BIGINT NOT NULL,
    predicted_next_month DOUBLE NOT NULL,
    predicted_next_three_months DOUBLE NOT NULL,
    expected_requirement INT NOT NULL,
    current_stock INT NOT NULL,
    available_after_demand INT NOT NULL,
    recommended_reorder_qty INT NOT NULL,
    shortage_risk ENUM('CRITICAL_SHORTAGE', 'LOW_STOCK', 'SUFFICIENT_STOCK') NOT NULL,
    confidence_score DOUBLE NOT NULL,
    model_r2_score DOUBLE,
    model_mae DOUBLE,
    explanation TEXT,
    predicted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dp_part FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id) ON DELETE CASCADE
);

-- 10. maintenance_predictions
CREATE TABLE IF NOT EXISTS maintenance_predictions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    machine_id BIGINT NOT NULL,
    risk_level ENUM('HIGH_RISK', 'MEDIUM_RISK', 'LOW_RISK') NOT NULL,
    risk_probability DOUBLE NOT NULL,
    priority_score DOUBLE NOT NULL,
    operating_hours DOUBLE NOT NULL,
    previous_breakdowns INT NOT NULL,
    equipment_health_score DOUBLE NOT NULL,
    recommended_action VARCHAR(255),
    explanation TEXT,
    predicted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mp_machine FOREIGN KEY (machine_id) REFERENCES machines(id) ON DELETE CASCADE
);

-- 11. notifications
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    type ENUM('CRITICAL_SHORTAGE', 'LOW_INVENTORY', 'HIGH_RISK_MACHINE', 'UPCOMING_MAINTENANCE', 'DELAYED_MAINTENANCE', 'REORDER_RECOMMENDATION') NOT NULL,
    severity ENUM('CRITICAL', 'WARNING', 'INFO') NOT NULL DEFAULT 'INFO',
    target_role ENUM('ALL', 'ADMIN', 'MAINTENANCE_STAFF') NOT NULL DEFAULT 'ALL',
    related_entity_type VARCHAR(50),
    related_entity_id BIGINT,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
