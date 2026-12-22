import React, { useEffect, useState } from 'react';
import { Download, FileSpreadsheet } from 'lucide-react';
import api from '../api/client';
import { Spinner, EmptyState } from '../components/UI';

const REPORT_TYPES = [
  { id: 'inventory', label: 'Inventory Availability' },
  { id: 'predicted-demand', label: 'Predicted Demand' },
  { id: 'stock-shortage', label: 'Stock Shortages' },
  { id: 'consumption', label: 'Spare Parts Consumption' },
  { id: 'maintenance-priority', label: 'Maintenance Priority' },
  { id: 'maintenance-history', label: 'Maintenance History' },
];

export default function ReportsPage({ showToast }) {
  const [activeType, setActiveType] = useState('inventory');
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadReport = async (type) => {
    setLoading(true);
    try {
      const res = await api.get(`/reports/${type}`);
      setRows(res.data || []);
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to load report', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadReport(activeType);
  }, [activeType]);

  const handleExportCsv = async () => {
    try {
      const res = await api.get(`/reports/${activeType}/export`, { responseType: 'blob' });
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `${activeType}-report.csv`);
      document.body.appendChild(link);
      link.click();
      link.remove();
      showToast('CSV exported successfully', 'success');
    } catch {
      showToast('CSV export failed', 'error');
    }
  };

  const headers = rows.length > 0 ? Object.keys(rows[0]) : [];

  return (
    <div className="space-y-5">
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-3">
        <div className="flex flex-wrap gap-2">
          {REPORT_TYPES.map((rt) => (
            <button
              key={rt.id}
              onClick={() => setActiveType(rt.id)}
              className={`px-3.5 py-2 text-xs font-semibold rounded-lg border transition ${
                activeType === rt.id
                  ? 'bg-indigo-600 text-white border-indigo-600'
                  : 'bg-white text-slate-700 border-slate-300 hover:bg-slate-50'
              }`}
            >
              {rt.label}
            </button>
          ))}
        </div>

        <button
          onClick={handleExportCsv}
          className="inline-flex items-center gap-2 px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-sm font-semibold rounded-lg shadow-sm shrink-0"
        >
          <Download className="w-4 h-4" /> Export CSV
        </button>
      </div>

      {loading ? (
        <Spinner text="Generating report..." />
      ) : rows.length === 0 ? (
        <EmptyState title="No data for this report" />
      ) : (
        <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="px-5 py-3 border-b border-slate-200 flex items-center gap-2 text-sm font-semibold text-slate-800">
            <FileSpreadsheet className="w-4 h-4 text-indigo-600" />
            <span>{REPORT_TYPES.find((r) => r.id === activeType)?.label} ({rows.length} rows)</span>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 border-b border-slate-200 text-xs uppercase text-slate-500 font-semibold">
                <tr>
                  {headers.map((h) => (
                    <th key={h} className="px-4 py-3 whitespace-nowrap">{h.replace(/([A-Z])/g, ' $1')}</th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {rows.map((row, i) => (
                  <tr key={i} className="hover:bg-slate-50">
                    {headers.map((h) => (
                      <td key={h} className="px-4 py-3 text-slate-700 whitespace-nowrap">
                        {String(row[h] ?? '—')}
                      </td>
                    ))}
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
