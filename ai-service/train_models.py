"""
Model Training & Evaluation Script
----------------------------------
Trains:
1. RandomForestRegressor for spare parts demand forecasting.
2. RandomForestClassifier for machine maintenance risk classification.

Computes genuine evaluation metrics on held-out 20% test splits and persists
models and metadata in ./models/.
"""

import json
import os
from datetime import datetime, timezone

import joblib
import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestClassifier, RandomForestRegressor
from sklearn.metrics import (
    accuracy_score,
    f1_score,
    mean_absolute_error,
    r2_score,
    root_mean_squared_error,
)
from sklearn.model_selection import train_test_split

from data_generator import generate_demand_dataset, generate_maintenance_dataset

DEMAND_FEATURES = [
    "spare_part_id",
    "previous_consumption",
    "monthly_demand",
    "historical_maintenance_frequency",
    "machine_usage",
    "production_schedule",
    "seasonal_demand_pattern",
    "supplier_lead_time",
]

MAINTENANCE_FEATURES = [
    "operating_hours",
    "previous_breakdowns",
    "maintenance_history_count",
    "equipment_readings",
    "work_order_history_count",
    "machine_criticality",
    "production_importance",
]


def train_all():
    base_dir = os.path.dirname(os.path.abspath(__file__))
    datasets_dir = os.path.join(base_dir, "datasets")
    models_dir = os.path.join(base_dir, "models")
    os.makedirs(datasets_dir, exist_ok=True)
    os.makedirs(models_dir, exist_ok=True)

    demand_csv = os.path.join(datasets_dir, "synthetic_demand_history.csv")
    maint_csv = os.path.join(datasets_dir, "synthetic_machine_health.csv")

    if not os.path.exists(demand_csv):
        demand_df = generate_demand_dataset()
        demand_df.to_csv(demand_csv, index=False)
    else:
        demand_df = pd.read_csv(demand_csv)

    if not os.path.exists(maint_csv):
        maint_df = generate_maintenance_dataset()
        maint_df.to_csv(maint_csv, index=False)
    else:
        maint_df = pd.read_csv(maint_csv)

    # 1. Train Demand Forecasting RandomForestRegressor
    X_d = demand_df[DEMAND_FEATURES]
    y_d = demand_df["next_month_demand"]
    X_d_train, X_d_test, y_d_train, y_d_test = train_test_split(
        X_d, y_d, test_size=0.2, random_state=42
    )

    demand_model = RandomForestRegressor(
        n_estimators=150,
        max_depth=12,
        min_samples_split=4,
        random_state=42,
        n_jobs=-1,
    )
    demand_model.fit(X_d_train, y_d_train)
    y_d_pred = demand_model.predict(X_d_test)

    demand_mae = float(round(mean_absolute_error(y_d_test, y_d_pred), 4))
    demand_rmse = float(round(root_mean_squared_error(y_d_test, y_d_pred), 4))
    demand_r2 = float(round(r2_score(y_d_test, y_d_pred), 4))

    joblib.dump(demand_model, os.path.join(models_dir, "demand_regressor.joblib"))

    # 2. Train Maintenance Risk RandomForestClassifier
    X_m = maint_df[MAINTENANCE_FEATURES]
    y_m = maint_df["risk_label"]
    X_m_train, X_m_test, y_m_train, y_m_test = train_test_split(
        X_m, y_m, test_size=0.2, random_state=42, stratify=y_m
    )

    maint_model = RandomForestClassifier(
        n_estimators=150,
        max_depth=10,
        min_samples_split=4,
        class_weight="balanced",
        random_state=42,
        n_jobs=-1,
    )
    maint_model.fit(X_m_train, y_m_train)
    y_m_pred = maint_model.predict(X_m_test)

    maint_acc = float(round(accuracy_score(y_m_test, y_m_pred), 4))
    maint_f1 = float(round(f1_score(y_m_test, y_m_pred, average="macro"), 4))

    joblib.dump(maint_model, os.path.join(models_dir, "maintenance_classifier.joblib"))

    metadata = {
        "trained_at": datetime.now(timezone.utc).isoformat(),
        "dataset_source": "Synthetic manufacturing dataset (generated via data_generator.py)",
        "demand_model": {
            "algorithm": "RandomForestRegressor",
            "features": DEMAND_FEATURES,
            "train_samples": int(len(X_d_train)),
            "test_samples": int(len(X_d_test)),
            "metrics": {
                "mae": demand_mae,
                "rmse": demand_rmse,
                "r2_score": demand_r2,
            },
            "feature_importances": {
                feat: round(float(imp), 4)
                for feat, imp in zip(DEMAND_FEATURES, demand_model.feature_importances_)
            },
        },
        "maintenance_model": {
            "algorithm": "RandomForestClassifier",
            "features": MAINTENANCE_FEATURES,
            "classes": list(maint_model.classes_),
            "train_samples": int(len(X_m_train)),
            "test_samples": int(len(X_m_test)),
            "metrics": {
                "accuracy": maint_acc,
                "f1_macro": maint_f1,
            },
            "feature_importances": {
                feat: round(float(imp), 4)
                for feat, imp in zip(MAINTENANCE_FEATURES, maint_model.feature_importances_)
            },
        },
    }

    metadata_path = os.path.join(models_dir, "model_metadata.json")
    with open(metadata_path, "w", encoding="utf-8") as f:
        json.dump(metadata, f, indent=2)

    print("Models trained and saved successfully.")
    print(f"Demand Regressor -> MAE: {demand_mae}, RMSE: {demand_rmse}, R2: {demand_r2}")
    print(f"Maintenance Classifier -> Accuracy: {maint_acc}, F1-Macro: {maint_f1}")
    return metadata


if __name__ == "__main__":
    train_all()
