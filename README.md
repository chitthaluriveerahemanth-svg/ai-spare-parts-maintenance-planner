# AI-Based Spare Parts Demand and Maintenance Prioritization Planner

A full-stack, AI-powered manufacturing decision-support system built with **React + Vite + Tailwind CSS + Recharts**, **Java 17 + Spring Boot 3 + Spring Security (JWT)**, **Python + FastAPI + Scikit-learn**, and **MySQL 8.0**.

---

## Key Features

- **Role-Based Access Control (RBAC)**:
  - **ADMIN**: Full plant dashboard, machine & spare part CRUD, inventory management, AI demand forecasting, supplier management, reports & CSV export.
  - **MAINTENANCE_STAFF**: Assigned machines, maintenance work orders & status updates, machine risk levels, spare parts availability, and maintenance alerts.
- **Interactive Analytics Dashboard**: 8 real-time KPI cards + 5 Recharts visualizations + Explainable AI Recommendations.
- **AI Spare Parts Demand Forecasting**: `RandomForestRegressor` predicting 1-month and 3-month demand with confidence scores and genuine test-set metrics (`MAE`, `RMSE`, `R²`) trained on synthetic manufacturing data.
- **Inventory Shortage Detection**: Compares AI-predicted demand against current stock and supplier lead time to flag `CRITICAL_SHORTAGE`, `LOW_STOCK`, and `SUFFICIENT_STOCK` with reorder recommendations.
- **AI Maintenance Prioritization**: `RandomForestClassifier` classifying machines into `HIGH_RISK`, `MEDIUM_RISK`, and `LOW_RISK` with a transparent 0–100 priority score and explainable reasons.
- **Work Order & Supplier Management**: Complete CMMS workflow (`PENDING` → `IN_PROGRESS` → `COMPLETED`) and supplier lead-time tracking.
- **Notifications & CSV Reports**: Automated alerts and 6 exportable operational reports.

---

## Project Structure

```
├── ai-service/          # Python FastAPI + Scikit-learn Random Forest models & synthetic datasets
├── backend/             # Java 17 Spring Boot 3 REST API + Spring Security + JPA
├── frontend/            # React 18 + Vite + Tailwind CSS + Recharts SPA
├── database/            # MySQL 8.0 schema (11 tables) & seed SQL
└── documentation/       # Architecture & API documentation
```

---

## Prerequisites

- **Java 17+** & **Maven 3.9+**
- **Node.js 20+** & **npm**
- **Python 3.10+**
- **MySQL 8.0**

---

## Setup & Execution

### 1. Database Configuration (MySQL)

Run `database/schema.sql` in MySQL (or let Spring Boot auto-create the database on startup):

```sql
SOURCE database/schema.sql;
```

Configure credentials in `backend/src/main/resources/application.properties` or via environment variables:
- `MYSQL_HOST` (default: `localhost`)
- `MYSQL_PORT` (default: `3306`)
- `MYSQL_DB` (default: `spare_parts_planner`)
- `MYSQL_USER` (default: `root`)
- `MYSQL_PASSWORD` (default: `root`)

> **Note**: On first startup, Spring Boot's `DataInitializer` automatically seeds realistic sample machines, spare parts, suppliers, demand history, work orders, and BCrypt-hashed demo users if the `users` table is empty.

### 2. Python AI Service (`ai-service/`)

```bash
cd ai-service
pip install -r requirements.txt
python train_models.py
uvicorn main:app --host 0.0.0.0 --port 8000
```

- Swagger API docs available at: `http://localhost:8000/docs`

### 3. Spring Boot Backend (`backend/`)

```bash
cd backend
mvn spring-boot:run
```

- Backend API runs on: `http://localhost:8080`

### 4. React Frontend (`frontend/`)

```bash
cd frontend
npm install
npm run dev
```

- Frontend runs on: `http://localhost:5173`

---

## Sample Login Credentials (Development Only)

| Role | Username | Password |
|------|----------|----------|
| **Admin** | `admin` | `admin123` |
| **Maintenance Staff 1** | `staff1` | `staff123` |
| **Maintenance Staff 2** | `staff2` | `staff123` |

---

## Documentation

- [System Architecture](documentation/ARCHITECTURE.md)
- [REST API Reference](documentation/API_DOCUMENTATION.md)
