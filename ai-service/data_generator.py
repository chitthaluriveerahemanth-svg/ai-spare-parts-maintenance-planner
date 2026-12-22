"""
Synthetic Manufacturing Dataset Generator
---------------------------------------
Generates realistic synthetic datasets for:
1. Spare parts demand forecasting (RandomForestRegressor)
2. Machine maintenance risk classification (RandomForestClassifier)

NOTE: All generated data is synthetic for demonstration and model training
when historical plant ERP/CMMS exports are unavailable.
"""

import os
import numpy as np
import pandas as pd


def generate_demand_dataset(n_samples: int = 1500, seed: int = 42) -> pd.DataFrame:
    rng = np.random.default_rng(seed)

    spare_part_id = rng.integers(1, 51, size=n_samples)
    previous_consumption = rng.integers(1, 25, size=n_samples)
    monthly_demand = np.clip(
        previous_consumption + rng.normal(0, 2.5, size=n_samples), 1, 35
    ).round(1)
    historical_maintenance_frequency = rng.integers(1, 10, size=n_samples)
    machine_usage = rng.uniform(120.0, 720.0, size=n_samples).round(1)  # hours/month
    production_schedule = rng.uniform(0.55, 1.35, size=n_samples).round(2)  # load factor
    seasonal_demand_pattern = rng.uniform(0.80, 1.30, size=n_samples).round(2)
    supplier_lead_time = rng.integers(2, 21, size=n_samples)

    # Underlying realistic demand relationship with noise
    base_signal = (
        0.42 * previous_consumption
        + 0.45 * monthly_demand
        + 0.55 * historical_maintenance_frequency
        + 0.008 * machine_usage
        + 3.2 * (production_schedule - 0.8)
        + 2.8 * (seasonal_demand_pattern - 1.0)
        + 0.06 * supplier_lead_time
    )
    noise = rng.normal(0, 1.35, size=n_samples)
    next_month_demand = np.clip(base_signal + noise, 1.0, 60.0).round(2)

    df = pd.DataFrame(
        {
            "spare_part_id": spare_part_id,
            "previous_consumption": previous_consumption,
            "monthly_demand": monthly_demand,
            "historical_maintenance_frequency": historical_maintenance_frequency,
            "machine_usage": machine_usage,
            "production_schedule": production_schedule,
            "seasonal_demand_pattern": seasonal_demand_pattern,
            "supplier_lead_time": supplier_lead_time,
            "next_month_demand": next_month_demand,
            "is_synthetic": True,
        }
    )
    return df


def generate_maintenance_dataset(n_samples: int = 1500, seed: int = 42) -> pd.DataFrame:
    rng = np.random.default_rng(seed)

    operating_hours = rng.uniform(500.0, 22000.0, size=n_samples).round(1)
    previous_breakdowns = rng.integers(0, 10, size=n_samples)
    maintenance_history_count = rng.integers(1, 25, size=n_samples)
    # Equipment health/condition reading (0-100, lower = worse condition)
    equipment_readings = np.clip(
        98.0
        - (operating_hours / 380.0)
        - (previous_breakdowns * 4.2)
        + rng.normal(0, 7.5, size=n_samples),
        15.0,
        99.5,
    ).round(1)
    work_order_history_count = rng.integers(0, 18, size=n_samples)
    # Criticality: 1=LOW, 2=MEDIUM, 3=HIGH
    machine_criticality = rng.choice([1, 2, 3], size=n_samples, p=[0.25, 0.45, 0.30])
    production_importance = rng.integers(3, 11, size=n_samples)

    # Risk latent score
    latent_risk = (
        (operating_hours / 22000.0) * 28.0
        + previous_breakdowns * 5.8
        + (100.0 - equipment_readings) * 0.48
        + work_order_history_count * 1.1
        + machine_criticality * 6.5
        + production_importance * 1.2
        - maintenance_history_count * 0.45
        + rng.normal(0, 3.5, size=n_samples)
    )

    risk_label = np.where(
        latent_risk >= 62.0,
        "HIGH_RISK",
        np.where(latent_risk >= 40.0, "MEDIUM_RISK", "LOW_RISK"),
    )

    df = pd.DataFrame(
        {
            "operating_hours": operating_hours,
            "previous_breakdowns": previous_breakdowns,
            "maintenance_history_count": maintenance_history_count,
            "equipment_readings": equipment_readings,
            "work_order_history_count": work_order_history_count,
            "machine_criticality": machine_criticality,
            "production_importance": production_importance,
            "risk_label": risk_label,
            "is_synthetic": True,
        }
    )
    return df


def main():
    base_dir = os.path.dirname(os.path.abspath(__file__))
    datasets_dir = os.path.join(base_dir, "datasets")
    os.makedirs(datasets_dir, exist_ok=True)

    demand_df = generate_demand_dataset()
    demand_path = os.path.join(datasets_dir, "synthetic_demand_history.csv")
    demand_df.to_csv(demand_path, index=False)

    maint_df = generate_maintenance_dataset()
    maint_path = os.path.join(datasets_dir, "synthetic_machine_health.csv")
    maint_df.to_csv(maint_path, index=False)

    print(f"Generated synthetic demand dataset: {demand_path} ({len(demand_df)} rows)")
    print(f"Generated synthetic maintenance dataset: {maint_path} ({len(maint_df)} rows)")


if __name__ == "__main__":
    main()
