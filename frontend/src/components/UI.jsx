import React from 'react';
import { X, Loader2, ChevronLeft, ChevronRight, AlertCircle, CheckCircle2, Info } from 'lucide-react';

export function StatusBadge({ value }) {
  const map = {
    HIGH: 'bg-red-50 text-red-700 border-red-200',
    HIGH_RISK: 'bg-red-50 text-red-700 border-red-200',
    CRITICAL: 'bg-red-50 text-red-700 border-red-200',
    CRITICAL_SHORTAGE: 'bg-red-50 text-red-700 border-red-200',
    OUT_OF_STOCK: 'bg-red-50 text-red-700 border-red-200',
    MEDIUM: 'bg-amber-50 text-amber-700 border-amber-200',
    MEDIUM_RISK: 'bg-amber-50 text-amber-700 border-amber-200',
    LOW_STOCK: 'bg-amber-50 text-amber-700 border-amber-200',
    UNDER_MAINTENANCE: 'bg-amber-50 text-amber-700 border-amber-200',
    PENDING: 'bg-amber-50 text-amber-700 border-amber-200',
    WARNING: 'bg-amber-50 text-amber-700 border-amber-200',
    IN_PROGRESS: 'bg-blue-50 text-blue-700 border-blue-200',
    INFO: 'bg-blue-50 text-blue-700 border-blue-200',
    IDLE: 'bg-slate-100 text-slate-600 border-slate-200',
    LOW: 'bg-emerald-50 text-emerald-700 border-emerald-200',
    LOW_RISK: 'bg-emerald-50 text-emerald-700 border-emerald-200',
    OPERATIONAL: 'bg-emerald-50 text-emerald-700 border-emerald-200',
    SUFFICIENT_STOCK: 'bg-emerald-50 text-emerald-700 border-emerald-200',
    COMPLETED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  };
  const cls = map[value] || 'bg-slate-100 text-slate-700 border-slate-200';
  return (
    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium border ${cls}`}>
      {String(value || '').replace(/_/g, ' ')}
    </span>
  );
}

export function Modal({ open, onClose, title, children, maxWidth = 'max-w-lg' }) {
  if (!open) return null;
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 backdrop-blur-sm p-4">
      <div className={`bg-white rounded-xl shadow-xl border border-slate-200 w-full ${maxWidth} max-h-[90vh] flex flex-col`}>
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-200">
          <h3 className="text-lg font-semibold text-slate-900">{title}</h3>
          <button onClick={onClose} className="text-slate-400 hover:text-slate-600 p-1 rounded-lg hover:bg-slate-100">
            <X className="w-5 h-5" />
          </button>
        </div>
        <div className="p-6 overflow-y-auto">{children}</div>
      </div>
    </div>
  );
}

export function Spinner({ text = 'Loading data...' }) {
  return (
    <div className="flex flex-col items-center justify-center py-16 text-slate-500">
      <Loader2 className="w-8 h-8 animate-spin text-indigo-600 mb-3" />
      <span className="text-sm font-medium">{text}</span>
    </div>
  );
}

export function EmptyState({ title = 'No records found', subtitle = 'Try adjusting your search or add a new entry.' }) {
  return (
    <div className="text-center py-12 px-4 bg-white rounded-xl border border-dashed border-slate-300">
      <p className="text-slate-700 font-medium">{title}</p>
      <p className="text-slate-500 text-sm mt-1">{subtitle}</p>
    </div>
  );
}

export function Pagination({ page, totalPages, onPageChange }) {
  if (totalPages <= 1) return null;
  return (
    <div className="flex items-center justify-between px-4 py-3 border-t border-slate-200 bg-white rounded-b-xl">
      <span className="text-xs text-slate-500">
        Page <strong className="text-slate-700">{page}</strong> of <strong className="text-slate-700">{totalPages}</strong>
      </span>
      <div className="flex items-center gap-1">
        <button
          disabled={page <= 1}
          onClick={() => onPageChange(page - 1)}
          className="p-1.5 rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50 disabled:opacity-40"
        >
          <ChevronLeft className="w-4 h-4" />
        </button>
        <button
          disabled={page >= totalPages}
          onClick={() => onPageChange(page + 1)}
          className="p-1.5 rounded-lg border border-slate-200 text-slate-600 hover:bg-slate-50 disabled:opacity-40"
        >
          <ChevronRight className="w-4 h-4" />
        </button>
      </div>
    </div>
  );
}

export function Toast({ toast, onDismiss }) {
  if (!toast) return null;
  const styles = {
    success: 'bg-emerald-900 text-white border-emerald-700',
    error: 'bg-red-900 text-white border-red-700',
    info: 'bg-slate-900 text-white border-slate-700',
  };
  const Icon = toast.type === 'error' ? AlertCircle : toast.type === 'success' ? CheckCircle2 : Info;
  return (
    <div className={`fixed bottom-5 right-5 z-50 flex items-center gap-3 px-4 py-3 rounded-xl shadow-lg border ${styles[toast.type || 'info']}`}>
      <Icon className="w-5 h-5 shrink-0" />
      <span className="text-sm font-medium">{toast.message}</span>
      <button onClick={onDismiss} className="ml-2 opacity-75 hover:opacity-100">
        <X className="w-4 h-4" />
      </button>
    </div>
  );
}
