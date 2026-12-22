import React, { useEffect, useState } from 'react';
import { Plus, Search, Edit2, Trash2, ArrowUpDown, AlertTriangle, TrendingUp } from 'lucide-react';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';
import { Modal, Pagination, Spinner, StatusBadge, EmptyState } from '../components/UI';

const emptyForm = {
  partCode: '',
  name: '',
  category: '',
  machineId: '',
  availableQuantity: 10,
  minimumStockLevel: 5,
  unitPrice: 50,
  supplierId: '',
  supplierLeadTimeDays: 7,
  criticalityLevel: 'MEDIUM',
};

export default function SparePartsPage({ showToast }) {
  const { isAdmin } = useAuth();
  const [parts, setParts] = useState([]);
  const [machines, setMachines] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [stockFilter, setStockFilter] = useState('ALL');
  const [page, setPage] = useState(1);

  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(emptyForm);

  const [stockModalOpen, setStockModalOpen] = useState(false);
  const [stockPart, setStockPart] = useState(null);
  const [stockForm, setStockForm] = useState({ transactionType: 'RESTOCK', quantity: 5, note: '' });

  const pageSize = 7;

  const loadData = async () => {
    setLoading(true);
    try {
      const [pRes, mRes, sRes] = await Promise.all([
        api.get('/spare-parts'),
        api.get('/machines'),
        api.get('/suppliers'),
      ]);
      setParts(pRes.data);
      setMachines(mRes.data);
      setSuppliers(sRes.data);
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to load spare parts', 'error');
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

  const openEdit = (p) => {
    setEditingId(p.id);
    setForm({
      partCode: p.partCode,
      name: p.name,
      category: p.category,
      machineId: p.machine?.id || '',
      availableQuantity: p.availableQuantity,
      minimumStockLevel: p.minimumStockLevel,
      unitPrice: p.unitPrice,
      supplierId: p.supplier?.id || '',
      supplierLeadTimeDays: p.supplierLeadTimeDays,
      criticalityLevel: p.criticalityLevel,
    });
    setModalOpen(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        ...form,
        machineId: form.machineId ? Number(form.machineId) : null,
        supplierId: form.supplierId ? Number(form.supplierId) : null,
        availableQuantity: Number(form.availableQuantity),
        minimumStockLevel: Number(form.minimumStockLevel),
        unitPrice: Number(form.unitPrice),
        supplierLeadTimeDays: Number(form.supplierLeadTimeDays),
      };
      if (editingId) {
        await api.put(`/spare-parts/${editingId}`, payload);
        showToast('Spare part updated', 'success');
      } else {
        await api.post('/spare-parts', payload);
        showToast('Spare part added', 'success');
      }
      setModalOpen(false);
      loadData();
    } catch (err) {
      showToast(err.response?.data?.message || 'Save failed', 'error');
    }
  };

  const handleStockUpdate = async (e) => {
    e.preventDefault();
    try {
      await api.post(`/spare-parts/${stockPart.id}/stock`, {
        ...stockForm,
        quantity: Number(stockForm.quantity),
      });
      showToast('Inventory updated successfully', 'success');
      setStockModalOpen(false);
      loadData();
    } catch (err) {
      showToast(err.response?.data?.message || 'Stock update failed', 'error');
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this spare part?')) return;
    try {
      await api.delete(`/spare-parts/${id}`);
      showToast('Spare part deleted', 'success');
      loadData();
    } catch (err) {
      showToast(err.response?.data?.message || 'Delete failed', 'error');
    }
  };

  const runForecast = async (id) => {
    try {
      const res = await api.post(`/ai/predict-demand/${id}`);
      showToast(`Predicted 1M Demand: ${res.data.predictedNextMonth} units (${res.data.shortageRisk.replace('_', ' ')})`, 'info');
    } catch (err) {
      showToast(err.response?.data?.message || 'AI service unavailable', 'error');
    }
  };

  const outOfStockCount = parts.filter((p) => p.availableQuantity === 0).length;
  const lowStockCount = parts.filter((p) => p.availableQuantity > 0 && p.availableQuantity <= p.minimumStockLevel).length;

  const filtered = parts.filter((p) => {
    const q = search.toLowerCase();
    const matchesSearch =
      p.name?.toLowerCase().includes(q) ||
      p.partCode?.toLowerCase().includes(q) ||
      p.category?.toLowerCase().includes(q);
    if (!matchesSearch) return false;
    if (stockFilter === 'OUT') return p.availableQuantity === 0;
    if (stockFilter === 'LOW') return p.availableQuantity > 0 && p.availableQuantity <= p.minimumStockLevel;
    return true;
  });

  const totalPages = Math.ceil(filtered.length / pageSize) || 1;
  const paged = filtered.slice((page - 1) * pageSize, page * pageSize);

  if (loading) return <Spinner text="Loading spare parts inventory..." />;

  return (
    <div className="space-y-5">
      {(outOfStockCount > 0 || lowStockCount > 0) && (
        <div className="flex flex-wrap gap-3">
          {outOfStockCount > 0 && (
            <div className="flex items-center gap-2 px-4 py-2.5 bg-red-50 border border-red-200 text-red-800 rounded-xl text-sm font-medium">
              <AlertTriangle className="w-4 h-4 text-red-600" />
              {outOfStockCount} part(s) are OUT OF STOCK!
            </div>
          )}
          {lowStockCount > 0 && (
            <div className="flex items-center gap-2 px-4 py-2.5 bg-amber-50 border border-amber-200 text-amber-800 rounded-xl text-sm font-medium">
              <AlertTriangle className="w-4 h-4 text-amber-600" />
              {lowStockCount} part(s) are at LOW STOCK levels.
            </div>
          )}
        </div>
      )}

      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div className="flex flex-wrap items-center gap-3">
          <div className="relative w-full sm:w-64">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
            <input
              type="text"
              value={search}
              onChange={(e) => { setSearch(e.target.value); setPage(1); }}
              placeholder="Search part code, name, category..."
              className="pl-9 pr-4 py-2 bg-white border border-slate-300 rounded-lg text-sm w-full outline-none focus:ring-2 focus:ring-indigo-500"
            />
          </div>
          <select
            value={stockFilter}
            onChange={(e) => { setStockFilter(e.target.value); setPage(1); }}
            className="px-3 py-2 bg-white border border-slate-300 rounded-lg text-sm outline-none"
          >
            <option value="ALL">All Stock Levels</option>
            <option value="LOW">Low Stock Only</option>
            <option value="OUT">Out of Stock Only</option>
          </select>
        </div>

        {isAdmin && (
          <button
            onClick={openCreate}
            className="inline-flex items-center gap-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-sm font-semibold rounded-lg shadow-sm"
          >
            <Plus className="w-4 h-4" /> Add Spare Part
          </button>
        )}
      </div>

      {paged.length === 0 ? (
        <EmptyState title="No spare parts found" />
      ) : (
        <div className="bg-white rounded-xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 border-b border-slate-200 text-xs uppercase text-slate-500 font-semibold">
                <tr>
                  <th className="px-4 py-3">Part</th>
                  <th className="px-4 py-3">Machine</th>
                  <th className="px-4 py-3">Stock / Min</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3">Supplier / Lead</th>
                  <th className="px-4 py-3">Criticality</th>
                  <th className="px-4 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {paged.map((p) => {
                  const status = p.availableQuantity === 0 ? 'OUT_OF_STOCK'
                    : p.availableQuantity <= p.minimumStockLevel ? 'LOW_STOCK' : 'SUFFICIENT_STOCK';
                  return (
                    <tr key={p.id} className="hover:bg-slate-50">
                      <td className="px-4 py-3">
                        <div className="font-semibold text-slate-900">{p.name}</div>
                        <div className="text-xs text-slate-500">{p.partCode} &bull; {p.category} &bull; ${Number(p.unitPrice).toFixed(2)}</div>
                      </td>
                      <td className="px-4 py-3 text-slate-700 text-xs">{p.machine ? p.machine.name : 'General Plant'}</td>
                      <td className="px-4 py-3 font-semibold text-slate-900">
                        {p.availableQuantity} <span className="text-xs font-normal text-slate-500">/ min {p.minimumStockLevel}</span>
                      </td>
                      <td className="px-4 py-3"><StatusBadge value={status} /></td>
                      <td className="px-4 py-3 text-xs text-slate-600">
                        <div>{p.supplier?.name || 'N/A'}</div>
                        <div>{p.supplierLeadTimeDays} days lead</div>
                      </td>
                      <td className="px-4 py-3"><StatusBadge value={p.criticalityLevel} /></td>
                      <td className="px-4 py-3 text-right space-x-1 whitespace-nowrap">
                        <button
                          onClick={() => runForecast(p.id)}
                          title="Run AI Demand Forecast"
                          className="inline-flex items-center gap-1 px-2 py-1.5 text-xs font-medium bg-indigo-50 text-indigo-700 hover:bg-indigo-100 rounded-lg"
                        >
                          <TrendingUp className="w-3.5 h-3.5" /> Forecast
                        </button>
                        <button
                          onClick={() => { setStockPart(p); setStockForm({ transactionType: 'RESTOCK', quantity: 5, note: '' }); setStockModalOpen(true); }}
                          title="Update Stock"
                          className="inline-flex items-center gap-1 px-2 py-1.5 text-xs font-medium bg-slate-100 text-slate-700 hover:bg-slate-200 rounded-lg"
                        >
                          <ArrowUpDown className="w-3.5 h-3.5" /> Stock
                        </button>
                        {isAdmin && (
                          <>
                            <button onClick={() => openEdit(p)} className="p-1.5 text-slate-500 hover:text-indigo-600 rounded-lg"><Edit2 className="w-4 h-4" /></button>
                            <button onClick={() => handleDelete(p.id)} className="p-1.5 text-slate-500 hover:text-red-600 rounded-lg"><Trash2 className="w-4 h-4" /></button>
                          </>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
          <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
        </div>
      )}

      <Modal open={modalOpen} onClose={() => setModalOpen(false)} title={editingId ? 'Edit Spare Part' : 'Add Spare Part'} maxWidth="max-w-2xl">
        <form onSubmit={handleSave} className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Part Code *</label>
            <input required value={form.partCode} onChange={(e) => setForm({ ...form, partCode: e.target.value })} placeholder="PRT-111" className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Part Name *</label>
            <input required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="Spindle Bearing" className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Category *</label>
            <input required value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })} placeholder="Bearings" className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Associated Machine</label>
            <select value={form.machineId} onChange={(e) => setForm({ ...form, machineId: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm">
              <option value="">General Plant</option>
              {machines.map((m) => <option key={m.id} value={m.id}>{m.name} ({m.machineCode})</option>)}
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Available Quantity</label>
            <input type="number" min="0" required value={form.availableQuantity} onChange={(e) => setForm({ ...form, availableQuantity: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Minimum Stock Level</label>
            <input type="number" min="0" required value={form.minimumStockLevel} onChange={(e) => setForm({ ...form, minimumStockLevel: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Unit Price ($)</label>
            <input type="number" step="0.01" min="0" required value={form.unitPrice} onChange={(e) => setForm({ ...form, unitPrice: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Supplier</label>
            <select value={form.supplierId} onChange={(e) => setForm({ ...form, supplierId: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm">
              <option value="">Select Supplier</option>
              {suppliers.map((s) => <option key={s.id} value={s.id}>{s.name} ({s.averageDeliveryDays}d)</option>)}
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Lead Time (Days)</label>
            <input type="number" min="1" value={form.supplierLeadTimeDays} onChange={(e) => setForm({ ...form, supplierLeadTimeDays: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Criticality</label>
            <select value={form.criticalityLevel} onChange={(e) => setForm({ ...form, criticalityLevel: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm">
              <option value="HIGH">High</option>
              <option value="MEDIUM">Medium</option>
              <option value="LOW">Low</option>
            </select>
          </div>
          <div className="sm:col-span-2 flex justify-end gap-2 pt-3 border-t border-slate-200">
            <button type="button" onClick={() => setModalOpen(false)} className="px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-100 rounded-lg">Cancel</button>
            <button type="submit" className="px-4 py-2 text-sm font-semibold bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg">Save Part</button>
          </div>
        </form>
      </Modal>

      <Modal open={stockModalOpen} onClose={() => setStockModalOpen(false)} title={`Update Stock: ${stockPart?.name || ''}`}>
        <form onSubmit={handleStockUpdate} className="space-y-4">
          <div className="text-sm text-slate-600">Current Stock: <strong className="text-slate-900">{stockPart?.availableQuantity}</strong> units</div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Transaction Type</label>
            <select value={stockForm.transactionType} onChange={(e) => setStockForm({ ...stockForm, transactionType: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm">
              <option value="RESTOCK">Restock (+ Add)</option>
              <option value="CONSUMPTION">Consumption (- Deduct)</option>
              <option value="ADJUSTMENT">Direct Adjustment (Set Exact Qty)</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Quantity</label>
            <input type="number" min="0" required value={stockForm.quantity} onChange={(e) => setStockForm({ ...stockForm, quantity: e.target.value })} className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div>
            <label className="block text-xs font-medium text-slate-600 mb-1">Reference Note</label>
            <input value={stockForm.note} onChange={(e) => setStockForm({ ...stockForm, note: e.target.value })} placeholder="PO # or Work Order #" className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm" />
          </div>
          <div className="flex justify-end gap-2 pt-3 border-t border-slate-200">
            <button type="button" onClick={() => setStockModalOpen(false)} className="px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-100 rounded-lg">Cancel</button>
            <button type="submit" className="px-4 py-2 text-sm font-semibold bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg">Apply Update</button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
