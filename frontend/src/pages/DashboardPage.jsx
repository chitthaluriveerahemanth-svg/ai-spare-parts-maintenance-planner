import React, { useEffect, useState } from 'react';
import {
  Cpu, Package, Boxes, AlertTriangle, ShieldAlert, ClipboardList, Activity, TrendingUp, Sparkles
} from 'lucide-react';
import {
  ResponsiveContainer, LineChart, Line, BarChart, Bar, PieChart, Pie, Cell,
  XAxis, YAxis, CartesianGrid, Tooltip, Legend
} from 'recharts';
import api from '../api/client';
import { Spinner, StatusBadge } from '../components/UI';

export default function DashboardPage({ showToast, onNavigate }) {
  const [summary, setSummary] = useState(null);
  const [recommendations, setRecommendations] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    setLoading(true);
    try {
      const [sumRes, recRes] = await Promise.all([
        api.get('/dashboard/summary'),
        api.get('/ai/recommendations'),
      ]);
      setSummary(sumRes.data);
      setRecommendations(recRes.data || []);
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to load dashboard data', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  if (loading) return <Spinner text="Loading plant analytics & AI insights..." />;
  if (!summary) return null;

  const cards = [
    { label: 'Total Machines', value: summary.totalMachines, icon: Cpu, color: 'text-indigo-600 bg-indigo-50' },
    { label: 'Total Spare Parts', value: summary.totalSpareParts, icon: Package, color: 'text-blue-600 bg-blue-50' },
    { label: 'Available Inventory', value: `${summary.availableInventoryUnits} units`, icon: Boxes, color: 'text-emerald-600 bg-emerald-50' },
    { label: 'Low-Stock Items', value: summary.lowStockItems, icon: AlertTriangle, color: 'text-amber-600 bg-amber-50' },
    { label: 'Critical Spare Parts', value: summary.criticalSpareParts, icon: ShieldAlert, color: 'text-rose-600 bg-rose-50' },
    { label: 'Pending Maintenance', value: summary.pendingMaintenanceTasks, icon: ClipboardList, color: 'text-orange-600 bg-orange-50' },
    { label: 'High-Risk Machines', value: summary.highRiskMachines, icon: Activity, color: 'text-red-600 bg-red-50' },
    { label: 'Predicted 1M Demand', value: `${summary.predictedSparePartsDemand} units`, icon: TrendingUp, color: 'text-purple-600 bg-purple-50' },
  ];

  return (
    <div className="space-y-6">
      {/* KPI Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {cards.map((c) => {
          const Icon = c.icon;
          return (
            <div key={c.label} className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm flex items-center justify-between">
              <div>
                <p className="text-xs font-medium text-slate-500 uppercase tracking-wide">{c.label}</p>
                <p className="text-2xl font-bold text-slate-900 mt-1">{c.value}</p>
              </div>
              <div className={`p-3 rounded-xl ${c.color}`}>
                <Icon className="w-6 h-6" />
              </div>
            </div>
          );
        })}
      </div>

      {/* Charts Row 1 */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
          <h3 className="text-sm font-semibold text-slate-800 mb-4">Monthly Spare Parts Consumption</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={summary.monthlyConsumptionChart}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="month" tick={{ fontSize: 12 }} />
                <YAxis tick={{ fontSize: 12 }} />
                <Tooltip />
                <Line type="monotone" dataKey="consumption" name="Units Consumed" stroke="#4f46e5" strokeWidth={2.5} dot={{ r: 4 }} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
          <h3 className="text-sm font-semibold text-slate-800 mb-4">Inventory Stock Health</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={summary.inventoryStatusChart} dataKey="value" nameKey="name" cx="50%" cy="50%" innerRadius={50} outerRadius={80} paddingAngle={3}>
                  {summary.inventoryStatusChart.map((entry, idx) => (
                    <Cell key={idx} fill={entry.color} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend wrapperStyle={{ fontSize: '12px' }} />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Charts Row 2 */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 bg-white rounded-xl border border-slate-200 p-5 shadow-sm">
          <h3 className="text-sm font-semibold text-slate-800 mb-4">AI Demand Forecast vs Current Stock</h3>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={summary.demandForecastChart}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="part" tick={{ fontSize: 12 }} />
                <YAxis tick={{ fontSize: 12 }} />
                <Tooltip />
                <Legend wrapperStyle={{ fontSize: '12px' }} />
                <Bar dataKey="currentStock" name="Current Stock" fill="#10b981" radius={[4, 4, 0, 0]} />
                <Bar dataKey="predicted1M" name="Predicted 1M Demand" fill="#4f46e5" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="bg-white rounded-xl border border-slate-200 p-5 shadow-sm space-y-6">
          <div>
            <h3 className="text-sm font-semibold text-slate-800 mb-2">Machine Maintenance Risk</h3>
            <div className="h-28">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={summary.machineRiskChart} layout="vertical">
                  <XAxis type="number" hide />
                  <YAxis type="category" dataKey="risk" width={90} tick={{ fontSize: 11 }} />
                  <Tooltip />
                  <Bar dataKey="count" radius={[0, 4, 4, 0]}>
                    {summary.machineRiskChart.map((entry, i) => (
                      <Cell key={i} fill={entry.color} />
                    ))}
                  </Bar>
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>

          <div className="pt-2 border-t border-slate-100">
            <h3 className="text-sm font-semibold text-slate-800 mb-2">Work Order Completion</h3>
            <div className="h-28">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={summary.maintenanceCompletionChart} layout="vertical">
                  <XAxis type="number" hide />
                  <YAxis type="category" dataKey="status" width={90} tick={{ fontSize: 11 }} />
                  <Tooltip />
                  <Bar dataKey="count" radius={[0, 4, 4, 0]}>
                    {summary.maintenanceCompletionChart.map((entry, i) => (
                      <Cell key={i} fill={entry.color} />
                    ))}
                  </Bar>
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>
      </div>

      {/* Explainable AI Recommendation Engine */}
      <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="px-6 py-4 border-b border-slate-200 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Sparkles className="w-5 h-5 text-indigo-600" />
            <h3 className="text-base font-semibold text-slate-900">Explainable AI Decision Recommendations</h3>
          </div>
          <button
            onClick={() => onNavigate('forecasting')}
            className="text-xs font-medium text-indigo-600 hover:text-indigo-700"
          >
            View Full Forecast &rarr;
          </button>
        </div>
        <div className="divide-y divide-slate-100">
          {recommendations.slice(0, 5).map((rec, idx) => (
            <div key={idx} className="p-5 flex flex-col md:flex-row md:items-center justify-between gap-4 hover:bg-slate-50">
              <div className="space-y-1">
                <div className="flex flex-wrap items-center gap-2">
                  <span className="font-semibold text-slate-900">{rec.machineName}</span>
                  <span className="text-slate-400">&bull;</span>
                  <span className="text-sm font-medium text-indigo-700">{rec.sparePartName} ({rec.sparePartCode})</span>
                  <StatusBadge value={rec.shortageRisk} />
                  <StatusBadge value={rec.maintenancePriority} />
                </div>
                <p className="text-sm text-slate-700">
                  <strong>Action:</strong> {rec.reorderRecommendation}{' '}
                  <span className="text-slate-500">({rec.reorderReason})</span>
                </p>
                <p className="text-xs text-slate-500">
                  <strong>Maintenance Reason:</strong> {rec.maintenanceReason}
                </p>
              </div>
              <div className="flex items-center gap-4 shrink-0 text-right">
                <div>
                  <div className="text-xs text-slate-500">Stock / Demand</div>
                  <div className="text-sm font-bold text-slate-900">{rec.availableStock} / {rec.predictedDemand}</div>
                </div>
                <div>
                  <div className="text-xs text-slate-500">Priority</div>
                  <div className="text-sm font-bold text-indigo-600">{rec.priorityScore}/100</div>
                </div>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
