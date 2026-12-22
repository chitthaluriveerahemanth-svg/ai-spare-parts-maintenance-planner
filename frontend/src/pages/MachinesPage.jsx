import React, { useEffect, useState } from 'react';
import { Plus, Search, Edit2, Trash2, Activity, Cpu } from 'lucide-react';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';
import { Modal, Pagination, Spinner, StatusBadge, EmptyState } from '../components/UI';

const emptyForm = {
  machineCode: '',
  name: '',
  machineType: '',
  department: '',
  installationDate: '2023-01-15',
  operatingStatus: 'OPERATIONAL',
  criticalityLevel: 'MEDIUM',
  operatingHours: 1000,
  previousBreakdowns: 0,
  equipmentHealthScore: 85,
  productionImportance: 5,
  lastMaintenanceDate: '',
  nextMaintenanceDate: '',
  assignedStaffId: '',
};

export default function MachinesPage({ showToast }) {
  const { isAdmin } = useAuth();
  const [machines, setMachines] = useState([]);
  const [staffList, setStaffList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [page, setPage] = useState(1);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [submitting, setSubmitting] = useState(false);

  const pageSize = 6;

  const loadData = async () => {
    setLoading(true);
    try {
      const [mRes, sRes] = await Promise.all([
        api.get('/machines'),
        api.get('/auth/staff').catch(() => ({ data: [] })),
      ]);
      setMachines(mRes.data);
      setStaffList(sRes.data || []);
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to load machines', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const openCreate = () => {
    setEditingId(null);
    setForm(emptyForm);
    setModalOpen(true);
  };

  const openEdit = (m) => {
    setEditingId(m.id);
    setForm({
      machineCode: m.machineCode || '',
      name: m.name || '',
      machineType: m.machineType || '',
      department: m.department || '',
      installationDate: m.installationDate || '',
      operatingStatus: m.operatingStatus || 'OPERATIONAL',
      criticalityLevel: m.criticalityLevel || 'MEDIUM',
      operatingHours: m.operatingHours ?? 0,
      previousBreakdowns: m.previousBreakdowns ?? 0,
      equipmentHealthScore: m.equipmentHealthScore ?? 85,
      productionImportance: m.productionImportance ?? 5,
      lastMaintenanceDate: m.lastMaintenanceDate || '',
      nextMaintenanceDate: m.nextMaintenanceDate || '',
      assignedStaffId: m.assignedStaff?.id || '',
    });
    setModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const payload = {
        ...form,
        operatingHours: Number(form.operatingHours),
        previousBreakdowns: Number(form.previousBreakdowns),
        equipmentHealthScore: Number(form.equipmentHealthScore),
        productionImportance: Number(form.productionImportance),
        lastMaintenanceDate: form.lastMaintenanceDate || null,
        nextMaintenanceDate: form.nextMaintenanceDate || null,
        assignedStaffId: form.assignedStaffId ? Number(form.assignedStaffId) : null,
      };
      if (editingId) {
        await api.put(`/machines/${editingId}`, payload);
        showToast('Machine updated successfully', 'success');
      } else {
        await api.post('/machines', payload);
        showToast('Machine added successfully', 'success');
      }
      setModalOpen(false);
      loadData();
    } catch (err) {
      showToast(err.response?.data?.message || 'Operation failed', 'error');
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this machine and its associated records?')) return;
    try {
      await api.delete(`/machines/${id}`);
      showToast('Machine deleted', 'success');
      loadData();
    } catch (err) {
      showToast(err.response?.data?.message || 'Delete failed', 'error');
    }
  };

  const runAiRisk = async (id) => {
    try {
      const res = await api.post(`/ai/predict-maintenance/${id}`);
      showToast(`AI Risk: ${res.data.riskLevel.replace('_', ' ')} (Score ${res.data.priorityScore}/100)`, 'info');
    } catch (err) {
      showToast(err.response?.data?.message || 'AI service unavailable', 'error');
    }
  };

  const filtered = machines.filter((m) => {
    const q = search.toLowerCase();
    const matchesSearch =
      m.name?.toLowerCase().includes(q) ||
      m.machineCode?.toLowerCase().includes(q) ||
      m.department?.toLowerCase().includes(q) ||
      m.machineType?.toLowerCase().includes(q);
    const matchesStatus = statusFilter === 'ALL' || m.operatingStatus === statusFilter;
    return matchesSearch && matchesStatus;
  });

  const totalPages = Math.ceil(filtered.length / pageSize) || 1;
  const paged = filtered.slice((page - 1) * pageSize, page * pageSize);

  if (loading) return <Spinner text="Loading machines..." />;

  return (
    <div className="space-y-5">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div className="flex flex-wrap items-center gap-3">
          <div className="relative w-full sm:w-64">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
            <input
              type="text"
              value={search}
              onChange={(e) => { setSearch(e.target.value); setPage(1); }}
              placeholder="Search code, name, department..."
              className="pl-9 pr-4 py-2 bg-white border border-slate-300 rounded-lg text-sm w-full focus:ring-2 focus:ring-indigo-500 outline-none"
            />
          </div>
          <select
            value={statusFilter}
            onChange={(e) => { setStatusFilter(e.target.value); setPage(1); }}
            className="px-3 py-2 bg-white border border-slate-300 rounded-lg text-sm outline-none"
          >
            <option value="ALL">All Statuses</option>
            <option value="OPERATIONAL">Operational</option>
            <option value="UNDER_MAINTENANCE">Under Maintenance</option>
            <option value="CRITICAL">Critical</option>
            <option value="IDLE">Idle</option>
          </select>
        </div>

        {isAdmin && (
          <button
            onClick={openCreate}
            className="inline-flex items-center gap-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-lg shadow-sm transition"
          >
            <Plus className="w-4 h-4" />
            Add Machine
          </button>
        )}
      </div>

      {paged.length === 0 ? (
        <EmptyState title="No machines found" />
      ) : (
        <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 border-b border-slate-200 text-xs uppercase text-slate-500 font-semibold">
                <tr>
                  <th className="px-4 py-3">Machine</th>
                  <th className="px-4 py-3">Department</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Criticality</th>
                  <th className="px-4 py-3">Health / Hours</th>
                  <th className="px-4 py-3">Next Maint.</th>
                  <th className="px-4 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {paged.map((m) => (
                  <tr key={m.id} className="hover:bg-slate-50">
                    <td className="px-4 py-3">
                      <div className="flex items-center gap-2.5">
                        <div className="p-2 bg-slate-100 rounded-lg text-slate-600">
                          <Cpu className="w-4 h-4" />
                        </div>
                        <div>
                          <div className="font-semibold text-slate-900">{m.name}</div>
                          <div className="text-xs text-slate-500">{m.machineCode} &bull; {m.machineType}</div>
                        </div>
                      </div>
                    </td>
                    <td className="px-4 py-3 text-slate-700">{m.department}</td>
                    <td className="px-4 py-3"><StatusBadge value={m.operatingStatus} /></td>
                    <td className="px-4 py-3"><StatusBadge value={m.criticalityLevel} /></td>
                    <td className="px-4 py-3">
                      <div className="text-slate-900 font-medium">{m.equipmentHealthScore}/100</div>
                      <div className="text-xs text-slate-500">{Number(m.operatingHours).toLocaleString()} hrs &bull; {m.previousBreakdowns} breakdowns</div>
                    </td>
                    <td className="px-4 py-3 text-slate-600 text-xs">
                      {m.nextMaintenanceDate || '—'}
                    </td>
                    <td className="px-4 py-3 text-right space-x-1.5 whitespace-nowrap">
                      <button
                        onClick={() => runAiRisk(m.id)}
                        title="Run AI Risk Prediction"
                        className="inline-flex items-center gap-1 px-2.5 py-1.5 text-xs font-medium bg-indigo-50 text-indigo-700 hover:bg-indigo-100 rounded-lg"
                      >
                        <Activity className="w-3.5 h-3.5" /> AI Risk
                      </button>
                      {isAdmin && (
                        <>
                          <button onClick={() => openEdit(m)} className="p-1.5 text-slate-500 hover:text-indigo-600 rounded-lg hover:bg-slate-100">
                            <Edit2 className="w-4 h-4" />
                          </button>
                          <button onClick={() => handleDelete(m.id)} className="p-1.5 text-slate-500 hover:text-red-600 rounded-lg hover:bg-slate-100">
                            <Trash2 className="w-4 h-4" />
                          </button>
                        </>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        </div>
      )}

      <Modal open={modalOpen} onClose={() => setModalOpen(false)} title={editingId ? 'Edit Machine' : 'Add New Machine'} maxWidth="max-w-2xl">
        <form onSubmit={handleSubmit} className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Machine Code *</label>
            <input required value={form.machineCode} onChange={(e) => setForm({ ...form, machineCode: e.target.value })} placeholder="MCH-009" className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Machine Name *</label>
            <input required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="CNC Grinding Unit" className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Machine Type *</label>
            <input required value={form.machineType} onChange={(e) => setForm({ ...form, machineType: e.target.value })} placeholder="CNC Grinder" className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Department *</label>
            <input required value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} placeholder="CNC & Machining" className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Installation Date *</label>
            <input type="date" required value={form.installationDate} onChange={(e) => setForm({ ...form, installationDate: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Operating Status</label>
            <select value={form.operatingStatus} onChange={(e) => setForm({ ...form, operatingStatus: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm">
              <option value="OPERATIONAL">Operational</option>
              <option value="UNDER_MAINTENANCE">Under Maintenance</option>
              <option value="CRITICAL">Critical</option>
              <option value="IDLE">Idle</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Criticality Level</label>
            <select value={form.criticalityLevel} onChange={(e) => setForm({ ...form, criticalityLevel: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm">
              <option value="HIGH">High</option>
              <option value="MEDIUM">Medium</option>
              <option value="LOW">Low</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Assigned Staff</label>
            <select value={form.assignedStaffId} onChange={(e) => setForm({ ...form, assignedStaffId: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm">
              <option value="">Unassigned</option>
              {staffList.map((s) => <option key={s.id} value={s.id}>{s.fullName} ({s.department})</option>)}
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Operating Hours</label>
            <input type="number" step="0.1" value={form.operatingHours} onChange={(e) => setForm({ ...form, operatingHours: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Previous Breakdowns</label>
            <input type="number" value={form.previousBreakdowns} onChange={(e) => setForm({ ...form, previousBreakdowns: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Health Score (0-100)</label>
            <input type="number" step="0.1" min="0" max="100" value={form.equipmentHealthScore} onChange={(e) => setForm({ ...form, equipmentHealthScore: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Production Importance (1-10)</label>
            <input type="number" min="1" max="10" value={form.productionImportance} onChange={(e) => setForm({ ...form, productionImportance: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Last Maintenance Date</label>
            <input type="date" value={form.lastMaintenanceDate} onChange={(e) => setForm({ ...form, lastMaintenanceDate: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Next Maintenance Date</label>
            <input type="date" value={form.nextMaintenanceDate} onChange={(e) => setForm({ ...form, nextMaintenanceDate: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div className="sm:col-span-2 flex justify-end gap-2 pt-3 border-t border-slate-200">
            <button type="button" onClick={() => setModalOpen(false)} className="px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-100 rounded-lg">Cancel</button>
            <button type="submit" disabled={submitting} className="px-4 py-2 text-sm font-semibold bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg disabled:opacity-50">
              {submitting ? 'Saving...' : 'Save Machine'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
