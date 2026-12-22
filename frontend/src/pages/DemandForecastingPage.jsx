import React, { useEffect, useState } from 'react';
import { Sparkles, RefreshCw, AlertTriangle, CheckCircle2, Info } from 'lucide-react';
import { ResponsiveContainer, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend } from 'recharts';
import api from '../api/client';
import { Spinner, StatusBadge, EmptyState } from '../components/UI';

export default function DemandForecastingPage({ showToast }) {
  const [predictions, setPredictions] = useState([]);
  const [modelStatus, setModelStatus] = useState(null);
  const [loading, setLoading] = useState(true);
  const [running, setRunning] = useState(false);

  const loadData = async () => {
    setLoading(true);
    try {
      const [pRes, mRes] = await Promise.all([
        api.get('/ai/demand-predictions'),
        api.get('/ai/model-status'),
      ]);
      setPredictions(pRes.data || []);
      setModelStatus(mRes.data);
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to load demand forecasts', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const runBatchForecast = async () => {
    setRunning(true);
    try {
      const res = await api.post('/ai/predict-demand/all');
      setPredictions(res.data || []);
      showToast('AI Random Forest demand forecast updated for all parts', 'success');
    } catch (err) {
      showToast(err.response?.data?.message || 'AI service unavailable. Ensure FastAPI is running on port 8000.', 'error');
    } finally {
      setRunning(false);
    }
  };

  if (loading) return <Spinner text="Loading AI demand forecasts..." />;

  const metrics = modelStatus?.metadata?.demand_model?.metrics;
  const chartData = predictions.map((p) => ({
    part: p.sparePart?.partCode,
    stock: p.currentStock,
    nextMonth: p.predictedNextMonth,
    threeMonths: p.predictedNextThreeMonths,
  }));

  return (
    <div className="space-y-6">
      <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-2">
            <Sparkles className="w-5 h-5 text-indigo-600" />
            <h2 className="text-base font-semibold text-slate-900">Random Forest Demand Forecasting & Shortage Detection</h2>
          </div>
          <p className="text-xs text-slate-500 mt-1">
            {modelStatus?.status === 'READY' && metrics ? (
              <>
                Model Ready &bull; Test Set Metrics (Synthetic Dataset):{' '}
                <strong className="text-slate-700">R² = {metrics.r2_score}</strong>,{' '}
                <strong className="text-slate-700">MAE = {metrics.mae}</strong>,{' '}
                <strong className="text-slate-700">RMSE = {metrics.rmse}</strong>
              </>
            ) : (
              'AI FastAPI service status: ' + (modelStatus?.status || 'Unknown')
            )}
          </p>
        </div>

        <button
          onClick={runBatchForecast}
          disabled={running}
          className="inline-flex items-center gap-2 px-4 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-lg shadow-sm disabled:opacity-50"
        >
          <RefreshCw className={`w-4 h-4 ${running ? 'animate-spin' : ''}`} />
          {running ? 'Running Random Forest...' : 'Run AI Forecast for All Parts'}
        </button>
      </div>

      {chartData.length > 0 && (
        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
          <h3 className="text-sm font-semibold text-slate-800 mb-4">Current Stock vs 1-Month & 3-Month Predicted Demand</h3>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={chartData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="part" tick={{ fontSize: 12 }} />
                <YAxis tick={{ fontSize: 12 }} />
                <Tooltip />
                <Legend wrapperStyle={{ fontSize: '12px' }} />
                <Bar dataKey="stock" name="Available Stock" fill="#10b981" radius={[4, 4, 0, 0]} />
                <Bar dataKey="nextMonth" name="Next Month Demand" fill="#4f46e5" radius={[4, 4, 0, 0]} />
                <Bar dataKey="threeMonths" name="3-Month Demand" fill="#94a3b8" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      )}

      {predictions.length === 0 ? (
        <EmptyState title="No forecasts generated yet" subtitle="Click 'Run AI Forecast for All Parts' to generate predictions." />
      ) : (
        <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 border-b border-slate-200 text-xs uppercase text-slate-500 font-semibold">
                <tr>
                  <th className="px-4 py-3">Spare Part</th>
                  <th className="px-4 py-3">Current Stock</th>
                  <th className="px-4 py-3">1-Month Forecast</th>
                  <th className="px-4 py-3">3-Month Forecast</th>
                  <th className="px-4 py-3">After Demand</th>
                  <th className="px-4 py-3">Reorder Qty</th>
                  <th className="px-4 py-3">Shortage Risk</th>
                  <th className="px-4 py-3">Confidence</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {predictions.map((dp) => (
                  <tr key={dp.id} className="hover:bg-slate-50">
                    <td className="px-4 py-3">
                      <div className="font-semibold text-slate-900">{dp.sparePart?.name}</div>
                      <div className="text-xs text-slate-500">{dp.sparePart?.partCode} &bull; Lead: {dp.sparePart?.supplierLeadTimeDays}d</div>
                      <div className="text-xs text-slate-500 mt-0.5 max-w-md">{dp.explanation}</div>
                    </td>
                    <td className="px-4 py-3 font-medium text-slate-900">{dp.currentStock}</td>
                    <td className="px-4 py-3 font-semibold text-indigo-700">{dp.predictedNextMonth}</td>
                    <td className="px-4 py-3 text-slate-700">{dp.predictedNextThreeMonths}</td>
                    <td className="px-4 py-3 font-semibold">
                      <span className={dp.availableAfterDemand < 0 ? 'text-red-600' : 'text-slate-800'}>
                        {dp.availableAfterDemand}
                      </span>
                    </td>
                    <td className="px-4 py-3">
                      {dp.recommendedReorderQty > 0 ? (
                        <span className="inline-flex items-center gap-1 font-bold text-indigo-700">
                          +{dp.recommendedReorderQty} units
                        </span>
                      ) : (
                        <span className="text-slate-400">0</span>
                      )}
                    </td>
                    <td className="px-4 py-3"><StatusBadge value={dp.shortageRisk} /></td>
                    <td className="px-4 py-3 text-xs font-medium text-slate-600">{Math.round(dp.confidenceScore * 100)}%</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
