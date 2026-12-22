import React, { useEffect, useState } from 'react';
import { Plus, Search, Trash2, CheckCircle, PlayCircle } from 'lucide-react';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';
import { Modal, Pagination, Spinner, StatusBadge, EmptyState } from '../components/UI';

const emptyForm = {
  machineId: '',
  maintenanceType: 'PREVENTIVE',
  problemDescription: '',
  priority: 'MEDIUM',
  assignedTechnicianId: '',
  sparePartId: '',
  sparePartsRequiredQty: 1,
  dueDate: '',
  notes: '',
};

export default function WorkOrdersPage({ showToast }) {
  const { isAdmin } = useAuth();
  const [orders, setOrders] = useState([]);
  const [machines, setMachines] = useState([]);
  const [parts, setParts] = useState([]);
  const [staff, setStaff] = useState([]);
  const [loading, setLoading] = useState(true);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(1);
  const [modalOpen, setModalOpen] = useState(false);
  const [form, setForm] = useState(emptyForm);

  const pageSize = 7;

  const loadData = async () => {
    setLoading(true);
    try {
      const [wRes, mRes, pRes, sRes] = await Promise.all([
        api.get('/work-orders'),
        api.get('/machines'),
        api.get('/spare-parts'),
        api.get('/auth/staff').catch(() => ({ data: [] })),
      ]);
      setOrders(wRes.data);
      setMachines(mRes.data);
      setParts(pRes.data);
      setStaff(sRes.data || []);
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to load work orders', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    try {
      await api.post('/work-orders', {
        ...form,
        machineId: Number(form.machineId),
        assignedTechnicianId: form.assignedTechnicianId ? Number(form.assignedTechnicianId) : null,
        sparePartId: form.sparePartId ? Number(form.sparePartId) : null,
        sparePartsRequiredQty: Number(form.sparePartsRequiredQty || 0),
        dueDate: form.dueDate || null,
      });
      showToast('Work order created', 'success');
      setModalOpen(false);
      setForm(emptyForm);
      loadData();
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to create work order', 'error');
    }
  };

  const updateStatus = async (id, status) => {
    try {
      await api.patch(`/work-orders/${id}/status`, { status });
      showToast(`Work order marked ${status.replace('_', ' ')}`, 'success');
      loadData();
    } catch (err) {
      showToast(err.response?.data?.message || 'Status update failed', 'error');
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this work order?')) return;
    try {
      await api.delete(`/work-orders/${id}`);
      showToast('Work order deleted', 'success');
      loadData();
    } catch (err) {
      showToast(err.response?.data?.message || 'Delete failed', 'error');
    }
  };

  const filtered = orders.filter((w) => {
    const q = search.toLowerCase();
    const matchesSearch =
      w.workOrderCode?.toLowerCase().includes(q) ||
      w.machine?.name?.toLowerCase().includes(q) ||
      w.problemDescription?.toLowerCase().includes(q);
    const matchesStatus = statusFilter === 'ALL' || w.status === statusFilter;
    return matchesSearch && matchesStatus;
  });

  const totalPages = Math.ceil(filtered.length / pageSize) || 1;
  const paged = filtered.slice((page - 1) * pageSize, page * pageSize);

  if (loading) return <Spinner text="Loading work orders..." />;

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
              placeholder="Search work order, machine..."
              className="pl-9 pr-4 py-2 bg-white border border-slate-300 rounded-lg text-sm w-full outline-none focus:ring-2 focus:ring-indigo-500"
            />
          </div>
          <select
            value={statusFilter}
            onChange={(e) => { setStatusFilter(e.target.value); setPage(1); }}
            className="px-3 py-2 bg-white border border-slate-300 rounded-lg text-sm outline-none"
          >
            <option value="ALL">All Statuses</option>
            <option value="PENDING">Pending</option>
            <option value="IN_PROGRESS">In Progress</option>
            <option value="COMPLETED">Completed</option>
          </select>
        </div>

        <button
          onClick={() => setModalOpen(true)}
          className="inline-flex items-center gap-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-lg shadow-sm"
        >
          <Plus className="w-4 h-4" /> Create Work Order
        </button>
      </div>

      {paged.length === 0 ? (
        <EmptyState title="No work orders found" />
      ) : (
        <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 border-b border-slate-200 text-xs uppercase text-slate-500 font-semibold">
                <tr>
                  <th className="px-4 py-3">Work Order</th>
                  <th className="px-4 py-3">Machine & Type</th>
                  <th className="px-4 py-3">Priority</th>
                  <th className="px-4 py-3">Technician</th>
                  <th className="px-4 py-3">Parts Required</th>
                  <th className="px-4 py-3">Due Date</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {paged.map((w) => (
                  <tr key={w.id} className="hover:bg-slate-50">
                    <td className="px-4 py-3">
                      <div className="font-semibold text-slate-900">{w.workOrderCode}</div>
                      <div className="text-xs text-slate-500 max-w-xs truncate">{w.problemDescription}</div>
                    </td>
                    <td className="px-4 py-3">
                      <div className="font-medium text-slate-800">{w.machine?.name}</div>
                      <div className="text-xs text-slate-500">{w.maintenanceType}</div>
                    </td>
                    <td className="px-4 py-3"><StatusBadge value={w.priority} /></td>
                    <td className="px-4 py-3 text-slate-700 text-xs">{w.assignedTechnician?.fullName || 'Unassigned'}</td>
                    <td className="px-4 py-3 text-xs text-slate-700">
                      {w.sparePart ? `${w.sparePartsRequiredQty}x ${w.sparePart.name}` : 'None'}
                    </td>
                    <td className="px-4 py-3 text-xs text-slate-600">{w.dueDate}</td>
                    <td className="px-4 py-3"><StatusBadge value={w.status} /></td>
                    <td className="px-4 py-3 text-right space-x-1 whitespace-nowrap">
                      {w.status === 'PENDING' && (
                        <button
                          onClick={() => updateStatus(w.id, 'IN_PROGRESS')}
                          className="inline-flex items-center gap-1 px-2.5 py-1 text-xs font-medium bg-blue-50 text-blue-700 hover:bg-blue-100 rounded-lg"
                        >
                          <PlayCircle className="w-3.5 h-3.5" /> Start
                        </button>
                      )}
                      {w.status !== 'COMPLETED' && (
                        <button
                          onClick={() => updateStatus(w.id, 'COMPLETED')}
                          className="inline-flex items-center gap-1 px-2.5 py-1 text-xs font-medium bg-emerald-50 text-emerald-700 hover:bg-emerald-100 rounded-lg"
                        >
                          <CheckCircle className="w-3.5 h-3.5" /> Complete
                        </button>
                      )}
                      {isAdmin && (
                        <button onClick={() => handleDelete(w.id)} className="p-1.5 text-slate-500 hover:text-red-600 rounded-lg">
                          <Trash2 className="w-4 h-4" />
                        </button>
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

      <Modal open={modalOpen} onClose={() => setModalOpen(false)} title="Create Maintenance Work Order" maxWidth="max-w-xl">
        <form onSubmit={handleCreate} className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div className="sm:col-span-2">
            <label className="block text-xs font-medium text-slate-600 mb-1">Machine *</label>
            <select required value={form.machineId} onChange={(e) => setForm({ ...form, machineId: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm">
              <option value="">Select Machine</option>
              {machines.map((m) => <option key={m.id} value={m.id}>{m.name} ({m.machineCode})</option>)}
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Maintenance Type</label>
            <select value={form.maintenanceType} onChange={(e) => setForm({ ...form, maintenanceType: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm">
              <option value="PREVENTIVE">Preventive</option>
              <option value="CORRECTIVE">Corrective</option>
              <option value="PREDICTIVE">Predictive</option>
              <option value="EMERGENCY">Emergency</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Priority</label>
            <select value={form.priority} onChange={(e) => setForm({ ...form, priority: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm">
              <option value="CRITICAL">Critical</option>
              <option value="HIGH">High</option>
              <option value="MEDIUM">Medium</option>
              <option value="LOW">Low</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Assigned Technician</label>
            <select value={form.assignedTechnicianId} onChange={(e) => setForm({ ...form, assignedTechnicianId: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm">
              <option value="">Auto-assign Machine Owner</option>
              {staff.map((s) => <option key={s.id} value={s.id}>{s.fullName}</option>)}
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Due Date</label>
            <input type="date" value={form.dueDate} onChange={(e) => setForm({ ...form, dueDate: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Spare Part Required</label>
            <select value={form.sparePartId} onChange={(e) => setForm({ ...form, sparePartId: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm">
              <option value="">None</option>
              {parts.map((p) => <option key={p.id} value={p.id}>{p.name} (Stock: {p.availableQuantity})</option>)}
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Required Qty</label>
            <input type="number" min="0" value={form.sparePartsRequiredQty} onChange={(e) => setForm({ ...form, sparePartsRequiredQty: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div className="sm:col-span-2">
            <label className="block text-xs font-medium text-slate-600 mb-1">Problem Description *</label>
            <textarea required rows="3" value={form.problemDescription} onChange={(e) => setForm({ ...form, problemDescription: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div className="sm:col-span-2 flex justify-end gap-2 pt-3 border-t border-slate-200">
            <button type="button" onClick={() => setModalOpen(false)} className="px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-100 rounded-lg">Cancel</button>
            <button type="submit" className="px-4 py-2 text-sm font-semibold bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg">Create Work Order</button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
