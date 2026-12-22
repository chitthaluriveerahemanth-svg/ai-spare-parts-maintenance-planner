"""
FastAPI AI/ML Microservice
--------------------------
Exposes:
- GET  /model-status
- POST /predict-demand
- POST /predict-maintenance-risk
"""

import json
import math
import os
from typing import Dict, List, Optional

import joblib
import numpy as np
import pandas as pd
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

from train_models import DEMAND_FEATURES, MAINTENANCE_FEATURES, train_all

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
MODELS_DIR = os.path.join(BASE_DIR, "models")
DEMAND_MODEL_PATH = os.path.join(MODELS_DIR, "demand_regressor.joblib")
MAINT_MODEL_PATH = os.path.join(MODELS_DIR, "maintenance_classifier.joblib")
METADATA_PATH = os.path.join(MODELS_DIR, "model_metadata.json")

app = FastAPI(
    title="SmartFactory AI Service",
    description="Random Forest Demand Forecasting & Maintenance Risk Prioritization API",
    version="1.0.0",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

demand_model = None
maint_model = None
model_metadata: Dict = {}


def load_or_train_models():
    global demand_model, maint_model, model_metadata
    if (
        not os.path.exists(DEMAND_MODEL_PATH)
        or not os.path.exists(MAINT_MODEL_PATH)
        or not os.path.exists(METADATA_PATH)
    ):
        model_metadata = train_all()
    else:
        with open(METADATA_PATH, "r", encoding="utf-8") as f:
            model_metadata = json.load(f)

    demand_model = joblib.load(DEMAND_MODEL_PATH)
    maint_model = joblib.load(MAINT_MODEL_PATH)


@app.on_event("startup")
def startup_event():
    load_or_train_models()


class DemandPredictionRequest(BaseModel):
    spare_part_id: int = Field(..., ge=1)
    previous_consumption: float = Field(..., ge=0)
    monthly_demand: float = Field(..., ge=0)
    historical_maintenance_frequency: int = Field(..., ge=0)
    machine_usage: float = Field(..., ge=0)
    production_schedule: float = Field(1.0, ge=0.1, le=3.0)
    seasonal_demand_pattern: float = Field(1.0, ge=0.5, le=2.5)
    supplier_lead_time: int = Field(7, ge=1)
    current_stock: Optional[int] = Field(None, ge=0)
    minimum_stock_level: Optional[int] = Field(None, ge=0)


class DemandPredictionResponse(BaseModel):
    spare_part_id: int
    predicted_next_month: float
    predicted_next_three_months: float
    expected_requirement: int
    confidence_score: float
    model_r2_score: float
    model_mae: float
    explanation: str


class MaintenanceRiskRequest(BaseModel):
    machine_id: int = Field(..., ge=1)
    operating_hours: float = Field(..., ge=0)
    previous_breakdowns: int = Field(..., ge=0)
    maintenance_history_count: int = Field(1, ge=0)
    equipment_readings: float = Field(75.0, ge=0, le=100)
    work_order_history_count: int = Field(0, ge=0)
    machine_criticality: int = Field(2, ge=1, le=3)  # 1=LOW, 2=MEDIUM, 3=HIGH
    production_importance: int = Field(5, ge=1, le=10)


class MaintenanceRiskResponse(BaseModel):
    machine_id: int
    risk_level: str
    risk_probability: float
    priority_score: float
    recommended_action: str
    reasons: List[str]
    explanation: str


@app.get("/model-status")
def get_model_status():
    if demand_model is None or maint_model is None:
        load_or_train_models()
    return {
        "status": "READY",
        "demand_model_loaded": demand_model is not None,
        "maintenance_model_loaded": maint_model is not None,
        "metadata": model_metadata,
    }


@app.post("/predict-demand", response_model=DemandPredictionResponse)
def predict_demand(req: DemandPredictionRequest):
    if demand_model is None:
        load_or_train_models()

    try:
        row = pd.DataFrame(
            [
                {
                    "spare_part_id": req.spare_part_id,
                    "previous_consumption": req.previous_consumption,
                    "monthly_demand": req.monthly_demand,
                    "historical_maintenance_frequency": req.historical_maintenance_frequency,
                    "machine_usage": req.machine_usage,
                    "production_schedule": req.production_schedule,
                    "seasonal_demand_pattern": req.seasonal_demand_pattern,
                    "supplier_lead_time": req.supplier_lead_time,
                }
            ]
        )[DEMAND_FEATURES]

        # Tree-level predictions to estimate prediction dispersion (confidence)
        tree_preds = np.array([tree.predict(row.values)[0] for tree in demand_model.estimators_])
        next_month = float(max(1.0, round(float(np.mean(tree_preds)), 2)))
        std_dev = float(np.std(tree_preds))

        # 3-month projection accounts for seasonal + production schedule momentum
        momentum = 0.5 * req.production_schedule + 0.5 * req.seasonal_demand_pattern
        next_three_months = float(round(next_month * 3.0 * (0.92 + 0.08 * momentum), 2))

        # Expected requirement for planning cycle (rounded up)
        expected_req = int(math.ceil(next_month))

        # Dispersion-based confidence bounded cleanly [0.55, 0.96]
        rel_uncertainty = std_dev / max(next_month, 1.0)
        confidence = float(round(max(0.55, min(0.96, 1.0 - rel_uncertainty * 0.6)), 3))

        metrics = model_metadata.get("demand_model", {}).get("metrics", {})
        r2 = float(metrics.get("r2_score", 0.0))
        mae = float(metrics.get("mae", 0.0))

        reasons = [
            f"Previous consumption ({req.previous_consumption:.1f}) and monthly baseline ({req.monthly_demand:.1f})",
            f"Machine usage ({req.machine_usage:.0f} hrs/mo) with {req.historical_maintenance_frequency} maintenance events",
            f"Production load factor ({req.production_schedule:.2f}x) & seasonal index ({req.seasonal_demand_pattern:.2f}x)",
        ]
        if req.current_stock is not None and expected_req > req.current_stock:
            reasons.append(
                f"Forecasted requirement ({expected_req} units) exceeds current stock ({req.current_stock} units)"
            )

        explanation = "; ".join(reasons) + "."

        return DemandPredictionResponse(
            spare_part_id=req.spare_part_id,
            predicted_next_month=next_month,
            predicted_next_three_months=next_three_months,
            expected_requirement=expected_req,
            confidence_score=confidence,
            model_r2_score=r2,
            model_mae=mae,
            explanation=explanation,
        )
    except Exception as exc:
        raise HTTPException(status_code=500, detail=f"Demand prediction failed: {exc}")


@app.post("/predict-maintenance-risk", response_model=MaintenanceRiskResponse)
def predict_maintenance_risk(req: MaintenanceRiskRequest):
    if maint_model is None:
        load_or_train_models()

    try:
        row = pd.DataFrame(
            [
                {
                    "operating_hours": req.operating_hours,
                    "previous_breakdowns": req.previous_breakdowns,
                    "maintenance_history_count": req.maintenance_history_count,
                    "equipment_readings": req.equipment_readings,
                    "work_order_history_count": req.work_order_history_count,
                    "machine_criticality": req.machine_criticality,
                    "production_importance": req.production_importance,
                }
            ]
        )[MAINTENANCE_FEATURES]

        probs = maint_model.predict_proba(row)[0]
        classes = list(maint_model.classes_)
        prob_map = {cls: float(p) for cls, p in zip(classes, probs)}
        predicted_risk = str(maint_model.predict(row)[0])

        # Transparent business-rule priority score (0-100)
        # Combines machine criticality (25%), condition/health (25%),
        # downtime/breakdown history (30%), and production importance (20%)
        criticality_score = (req.machine_criticality / 3.0) * 25.0
        condition_score = ((100.0 - req.equipment_readings) / 100.0) * 25.0
        breakdown_factor = min(1.0, (req.previous_breakdowns / 6.0) * 0.7 + (req.operating_hours / 20000.0) * 0.3)
        downtime_score = breakdown_factor * 30.0
        importance_score = (req.production_importance / 10.0) * 20.0

        priority_score = float(round(min(100.0, criticality_score + condition_score + downtime_score + importance_score), 1))

        risk_prob = float(round(prob_map.get(predicted_risk, max(probs)), 3))

        reasons: List[str] = []
        if req.machine_criticality == 3:
            reasons.append("Machine criticality is HIGH")
        elif req.machine_criticality == 2:
            reasons.append("Machine criticality is MEDIUM")
        else:
            reasons.append("Machine criticality is LOW")

        if req.previous_breakdowns >= 3:
            reasons.append(f"{req.previous_breakdowns} previous breakdowns indicate elevated failure risk")
        elif req.previous_breakdowns > 0:
            reasons.append(f"{req.previous_breakdowns} prior breakdown(s) recorded")

        if req.equipment_readings < 60:
            reasons.append(f"Equipment health reading is degraded ({req.equipment_readings:.1f}/100)")
        elif req.equipment_readings < 80:
            reasons.append(f"Equipment health reading shows moderate wear ({req.equipment_readings:.1f}/100)")
        else:
            reasons.append(f"Equipment health reading is healthy ({req.equipment_readings:.1f}/100)")

        if req.operating_hours >= 12000:
            reasons.append(f"High cumulative operating hours ({req.operating_hours:,.0f} hrs)")

        if req.production_importance >= 8:
            reasons.append(f"High production line importance ({req.production_importance}/10)")

        if predicted_risk == "HIGH_RISK":
            action = "Schedule immediate preventive/corrective maintenance and reserve critical spare parts."
        elif predicted_risk == "MEDIUM_RISK":
            action = "Plan maintenance inspection within 7 days and verify spare part stock availability."
        else:
            action = "Continue standard preventive maintenance schedule and routine sensor monitoring."

        return MaintenanceRiskResponse(
            machine_id=req.machine_id,
            risk_level=predicted_risk,
            risk_probability=risk_prob,
            priority_score=priority_score,
            recommended_action=action,
            reasons=reasons,
            explanation="; ".join(reasons) + ".",
        )
    except Exception as exc:
        raise HTTPException(status_code=500, detail=f"Maintenance risk prediction failed: {exc}")
