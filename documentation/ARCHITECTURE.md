# System Architecture — AI-Based Spare Parts Demand & Maintenance Prioritization Planner

## 1. High-Level Architecture

The system follows a decoupled three-tier + AI microservice architecture:

```
+-----------------------------+       HTTP / JSON (JWT)       +-----------------------------------+
|  React 18 + Vite Frontend   | <---------------------------> |  Spring Boot 3 (Java 17) Backend  |
|  Tailwind CSS + Recharts    |                               |  Spring Security + JPA + REST     |
+-----------------------------+                               +-----------------+-----------------+
                                                                                |
                                                +-------------------------------+-------------------------------+
                                                | JDBC (MySQL 8.0)                                              | HTTP / REST
                                                v                                                               v
                                  +---------------------------+                                   +-----------------------------+
                                  |   MySQL Database (11      |                                   |  Python FastAPI AI Service  |
                                  |   Normalized Tables)      |                                   |  Scikit-learn Random Forest |
                                  +---------------------------+                                   +-----------------------------+
```

## 2. Database Schema (11 Tables)

1. `users` — Authentication, BCrypt password hashes, `ADMIN` and `MAINTENANCE_STAFF` roles.
2. `suppliers` — Vendor details, average delivery lead times, performance ratings.
3. `machines` — Manufacturing assets, operating hours, health scores, criticality, assigned staff.
4. `spare_parts` — Part catalog, stock quantities, minimum thresholds, unit prices, supplier & machine links.
5. `inventory_transactions` — Audit log of `RESTOCK`, `CONSUMPTION`, and `ADJUSTMENT` movements.
6. `maintenance_records` — Historical maintenance logs, downtime hours, costs.
7. `work_orders` — Actionable maintenance tasks (`PENDING`, `IN_PROGRESS`, `COMPLETED`).
8. `demand_history` — Monthly historical spare parts consumption and operational context.
9. `demand_predictions` — Stored AI demand forecasts, shortage risk, and reorder quantities.
10. `maintenance_predictions` — Stored AI risk classifications (`HIGH_RISK`, `MEDIUM_RISK`, `LOW_RISK`) and priority scores.
11. `notifications` — Role-targeted alerts for shortages, high-risk machines, and maintenance schedules.

## 3. AI/ML Models

- **Demand Forecasting (`RandomForestRegressor`)**: Trained on synthetic manufacturing data (`ai-service/datasets/synthetic_demand_history.csv`) using 8 features: `spare_part_id`, `previous_consumption`, `monthly_demand`, `historical_maintenance_frequency`, `machine_usage`, `production_schedule`, `seasonal_demand_pattern`, and `supplier_lead_time`.
- **Maintenance Risk Classification (`RandomForestClassifier`)**: Trained on synthetic machine health data (`ai-service/datasets/synthetic_machine_health.csv`) using 7 features: `operating_hours`, `previous_breakdowns`, `maintenance_history_count`, `equipment_readings`, `work_order_history_count`, `machine_criticality`, and `production_importance`.
- **Explainable Priority Score**: Transparent business-rule weighting combining machine criticality (25%), equipment health degradation (25%), breakdown/operating-hour history (30%), and production importance (20%).
