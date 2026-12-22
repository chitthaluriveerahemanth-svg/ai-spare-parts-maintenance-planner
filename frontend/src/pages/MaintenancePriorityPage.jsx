import React, { useEffect, useState } from 'react';
import { Activity, RefreshCw, Wrench, ShieldAlert } from 'lucide-react';
import api from '../api/client';
import { Spinner, StatusBadge, EmptyState } from '../components/UI';

export default function MaintenancePriorityPage({ showToast, onNavigate }) {
  const [predictions, setPredictions] = useState([]);
  const [modelStatus, setModelStatus] = useState(null);
  const [loading, setLoading] = useState(true);
  const [running, setRunning] = useState(false);

  const loadData = async () => {
    setLoading(true);
    try {
      const [pRes, mRes] = await Promise.all([
        api.get('/ai/maintenance-predictions'),
        api.get('/ai/model-status'),
      ]);
      setPredictions(pRes.data || []);
      setModelStatus(mRes.data);
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to load maintenance predictions', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const runBatchRisk = async () => {
    setRunning(true);
    try {
      const res = await api.post('/ai/predict-maintenance/all');
      setPredictions(res.data || []);
      showToast('AI Maintenance Risk Classifier updated for all machines', 'success');
    } catch (err) {
      showToast(err.response?.data?.message || 'AI service unavailable', 'error');
    } finally {
      setRunning(false);
    }
  };

  const createWorkOrderFromPrediction = async (mp) => {
    try {
      await api.post('/work-orders', {
        machineId: mp.machine.id,
        maintenanceType: mp.riskLevel === 'HIGH_RISK' ? 'CORRECTIVE' : 'PREVENTIVE',
        priority: mp.riskLevel === 'HIGH_RISK' ? 'CRITICAL' : mp.riskLevel === 'MEDIUM_RISK' ? 'HIGH' : 'MEDIUM',
        problemDescription: `AI Priority (${mp.priorityScore}/100): ${mp.explanation}`,
        notes: mp.recommendedAction,
      });
      showToast(`Work order created for ${mp.machine.name}`, 'success');
      onNavigate('work-orders');
    } catch (err) {
      showToast(err.response?.data?.message || 'Could not create work order', 'error');
    }
  };

  if (loading) return <Spinner text="Loading AI maintenance prioritization..." />;

  const metrics = modelStatus?.metadata?.maintenance_model?.metrics;

  return (
    <div className="space-y-6">
      <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2">
            <Activity className="w-5 h-5 text-indigo-600" />
            <h2 className="text-base font-semibold text-slate-900">AI Maintenance Risk Classification & Priority Scoring</h2>
          </div>
          <p className="text-xs text-slate-500 mt-1">
            {modelStatus?.status === 'READY' && metrics ? (
              <>
                RandomForestClassifier Ready &bull; Test Set Metrics (Synthetic Dataset):{' '}
                <strong className="text-slate-700">Accuracy = {(metrics.accuracy * 100).toFixed(1)}%</strong>,{' '}
                <strong className="text-slate-700">F1-Macro = {metrics.f1_macro}</strong>
              </>
            ) : (
              'AI FastAPI service status: ' + (modelStatus?.status || 'Unknown')
            )}
          </p>
        </div>

        <button
          onClick={runBatchRisk}
          disabled={running}
          className="inline-flex items-center gap-2 px-4 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-lg shadow-sm disabled:opacity-50"
        >
          <RefreshCw className={`w-4 h-4 ${running ? 'animate-spin' : ''}`} />
          {running ? 'Evaluating Machines...' : 'Evaluate All Machines'}
        </button>
      </div>

      {predictions.length === 0 ? (
        <EmptyState title="No maintenance risk predictions yet" />
      ) : (
        <div className="grid grid-cols-1 gap-4">
          {predictions.map((mp, idx) => (
            <div key={mp.id} className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm flex flex-col lg:flex-row lg:items-center justify-between gap-4">
              <div className="space-y-2">
                <div className="flex flex-wrap items-center gap-2.5">
                  <span className="inline-flex items-center justify-center w-7 h-7 rounded-full bg-slate-900 text-white text-xs font-bold">
                    #{idx + 1}
                  </span>
                  <h3 className="text-base font-bold text-slate-900">{mp.machine?.name}</h3>
                  <span className="text-xs text-slate-500 font-mono">{mp.machine?.machineCode}</span>
                  <StatusBadge value={mp.riskLevel} />
                  <span className="text-xs font-medium text-slate-500">{mp.machine?.department}</span>
                </div>

                <p className="text-sm text-slate-700">
                  <strong>Reason:</strong> {mp.explanation}
                </p>
                <p className="text-xs text-indigo-700 font-medium">
                  <strong>Recommended Action:</strong> {mp.recommendedAction}
                </p>
              </div>

              <div className="flex flex-wrap items-center gap-6 shrink-0">
                <div className="text-center">
                  <div className="text-xs text-slate-500">Priority Score</div>
                  <div className="text-2xl font-bold text-slate-900">{mp.priorityScore}<span className="text-xs font-normal text-slate-400">/100</span></div>
                </div>
                <div className="text-center">
                  <div className="text-xs text-slate-500">Confidence</div>
                  <div className="text-sm font-semibold text-slate-700">{Math.round(mp.riskProbability * 100)}%</div>
                </div>
                <div className="text-center">
                  <div className="text-xs text-slate-500">Health / Hrs</div>
                  <div className="text-sm font-semibold text-slate-700">{mp.equipmentHealthScore}/100 &bull; {Number(mp.operatingHours).toLocaleString()}h</div>
                </div>
                <button
                  onClick={() => createWorkOrderFromPrediction(mp)}
                  className="inline-flex items-center gap-1.5 px-3.5 py-2 bg-slate-900 hover:bg-slate-800 text-white text-xs font-semibold rounded-lg transition"
                >
                  <Wrench className="w-3.5 h-3.5" /> Create Work Order
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
