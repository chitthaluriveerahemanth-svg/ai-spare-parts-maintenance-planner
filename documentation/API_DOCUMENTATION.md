# REST API Documentation

## Base URLs
- **Spring Boot Backend**: `http://localhost:8080/api`
- **Python FastAPI AI Service**: `http://localhost:8000`

---

## 1. Authentication (`/api/auth`)
- `POST /api/auth/login` — Authenticate with `{ "username", "password" }`, returns JWT token & user profile.
- `GET /api/auth/me` — Get current authenticated user.
- `GET /api/auth/staff` — List maintenance staff users.

## 2. Dashboard (`/api/dashboard`)
- `GET /api/dashboard/summary` — Returns KPI metrics and 5 chart datasets.

## 3. Machines (`/api/machines`)
- `GET /api/machines?search=...` — List all machines (filtered to assigned machines for `MAINTENANCE_STAFF`).
- `GET /api/machines/{id}` — Get machine details.
- `POST /api/machines` — Create machine (`ADMIN` only).
- `PUT /api/machines/{id}` — Update machine (`ADMIN` only).
- `DELETE /api/machines/{id}` — Delete machine (`ADMIN` only).

## 4. Spare Parts & Inventory (`/api/spare-parts`)
- `GET /api/spare-parts?search=...` — List spare parts.
- `GET /api/spare-parts/low-stock` — List low-stock parts.
- `GET /api/spare-parts/out-of-stock` — List out-of-stock parts.
- `GET /api/spare-parts/transactions` — List inventory transaction history.
- `POST /api/spare-parts` — Create spare part (`ADMIN` only).
- `PUT /api/spare-parts/{id}` — Update spare part (`ADMIN` only).
- `POST /api/spare-parts/{id}/stock` — Update stock (`RESTOCK`, `CONSUMPTION`, `ADJUSTMENT`).
- `DELETE /api/spare-parts/{id}` — Delete spare part (`ADMIN` only).

## 5. AI & Recommendations (`/api/ai`)
- `GET /api/ai/model-status` — Fetch FastAPI model readiness & genuine test-set metrics.
- `GET /api/ai/demand-predictions` — Latest demand predictions per spare part.
- `POST /api/ai/predict-demand/{partId}` — Run AI demand forecast for a single part.
- `POST /api/ai/predict-demand/all` — Run AI demand forecast for all parts.
- `GET /api/ai/maintenance-predictions` — Latest maintenance risk predictions per machine.
- `POST /api/ai/predict-maintenance/{machineId}` — Run AI risk classification for a machine.
- `POST /api/ai/predict-maintenance/all` — Run AI risk classification for all machines.
- `GET /api/ai/recommendations` — Combined explainable reorder & maintenance recommendations.

## 6. Work Orders (`/api/work-orders`)
- `GET /api/work-orders` — List work orders (assigned technician's orders for `MAINTENANCE_STAFF`).
- `POST /api/work-orders` — Create work order.
- `PUT /api/work-orders/{id}` — Update work order.
- `PATCH /api/work-orders/{id}/status` — Update status (`PENDING`, `IN_PROGRESS`, `COMPLETED`).
- `DELETE /api/work-orders/{id}` — Delete work order (`ADMIN` only).

## 7. Suppliers (`/api/suppliers`)
- `GET /api/suppliers`, `POST /api/suppliers`, `PUT /api/suppliers/{id}`, `DELETE /api/suppliers/{id}`.

## 8. Notifications (`/api/notifications`)
- `GET /api/notifications`, `GET /api/notifications/unread-count`, `PATCH /api/notifications/{id}/read`, `PATCH /api/notifications/read-all`.

## 9. Reports & CSV Export (`/api/reports`) — `ADMIN` only
- `GET /api/reports/{type}` and `GET /api/reports/{type}/export`
- Supported types: `inventory`, `predicted-demand`, `stock-shortage`, `consumption`, `maintenance-priority`, `maintenance-history`.

---

## Python FastAPI AI Endpoints (`http://localhost:8000`)
- `GET /model-status` — Model readiness, feature lists, and test evaluation metrics.
- `POST /predict-demand` — Random Forest Regressor prediction.
- `POST /predict-maintenance-risk` — Random Forest Classifier risk & priority score.
