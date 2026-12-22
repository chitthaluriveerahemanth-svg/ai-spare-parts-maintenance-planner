import unittest
from fastapi.testclient import TestClient
from main import app


class TestAiService(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.client = TestClient(app)

    def test_model_status(self):
        with self.client as client:
            res = client.get("/model-status")
            self.assertEqual(res.status_code, 200)
            data = res.json()
            self.assertEqual(data["status"], "READY")
            self.assertTrue(data["demand_model_loaded"])
            self.assertTrue(data["maintenance_model_loaded"])
            self.assertIn("r2_score", data["metadata"]["demand_model"]["metrics"])
            self.assertIn("accuracy", data["metadata"]["maintenance_model"]["metrics"])

    def test_predict_demand(self):
        with self.client as client:
            payload = {
                "spare_part_id": 1,
                "previous_consumption": 8,
                "monthly_demand": 9,
                "historical_maintenance_frequency": 3,
                "machine_usage": 480.0,
                "production_schedule": 1.15,
                "seasonal_demand_pattern": 1.05,
                "supplier_lead_time": 5,
                "current_stock": 2,
                "minimum_stock_level": 8,
            }
            res = client.post("/predict-demand", json=payload)
            self.assertEqual(res.status_code, 200)
            data = res.json()
            self.assertGreater(data["predicted_next_month"], 0)
            self.assertGreater(data["predicted_next_three_months"], data["predicted_next_month"])
            self.assertTrue(0.5 <= data["confidence_score"] <= 1.0)
            self.assertIn("exceeds current stock", data["explanation"])

    def test_predict_maintenance_risk_high(self):
        with self.client as client:
            payload = {
                "machine_id": 1,
                "operating_hours": 15000.0,
                "previous_breakdowns": 6,
                "maintenance_history_count": 4,
                "equipment_readings": 40.0,
                "work_order_history_count": 3,
                "machine_criticality": 3,
                "production_importance": 10,
            }
            res = client.post("/predict-maintenance-risk", json=payload)
            self.assertEqual(res.status_code, 200)
            data = res.json()
            self.assertEqual(data["risk_level"], "HIGH_RISK")
            self.assertGreaterEqual(data["priority_score"], 60.0)
            self.assertTrue(len(data["reasons"]) >= 3)


if __name__ == "__main__":
    unittest.main()
