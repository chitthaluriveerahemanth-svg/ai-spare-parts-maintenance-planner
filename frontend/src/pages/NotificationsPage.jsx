import React, { useEffect, useState } from 'react';
import { Bell, CheckCheck } from 'lucide-react';
import api from '../api/client';
import { Spinner, StatusBadge, EmptyState } from '../components/UI';

export default function NotificationsPage({ showToast, onUnreadChange }) {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadData = async () => {
    setLoading(true);
    try {
      const res = await api.get('/notifications');
      setNotifications(res.data || []);
      onUnreadChange?.();
    } catch (err) {
      showToast(err.response?.data?.message || 'Failed to load notifications', 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const markRead = async (id) => {
    try {
      await api.patch(`/notifications/${id}/read`);
      loadData();
    } catch {
      showToast('Failed to mark notification as read', 'error');
    }
  };

  const markAllRead = async () => {
    try {
      await api.patch('/notifications/read-all');
      showToast('All notifications marked as read', 'success');
      loadData();
    } catch {
      showToast('Failed to mark all as read', 'error');
    }
  };

  if (loading) return <Spinner text="Loading alerts & notifications..." />;

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <Bell className="w-5 h-5 text-indigo-600" />
          <h2 className="text-base font-semibold text-slate-900">System Alerts & Maintenance Notifications</h2>
        </div>
        <button
          onClick={markAllRead}
          className="inline-flex items-center gap-1.5 px-3.5 py-2 text-xs font-semibold bg-white border border-slate-300 hover:bg-slate-50 text-slate-700 rounded-lg"
        >
          <CheckCheck className="w-4 h-4 text-indigo-600" /> Mark All Read
        </button>
      </div>

      {notifications.length === 0 ? (
        <EmptyState title="No notifications" subtitle="You're all caught up." />
      ) : (
        <div className="space-y-3">
          {notifications.map((n) => (
            <div
              key={n.id}
              className={`p-4 rounded-xl border transition flex flex-col sm:flex-row sm:items-center justify-between gap-3 ${
                n.isRead ? 'bg-white border-slate-200 opacity-75' : 'bg-indigo-50/40 border-indigo-200 shadow-sm'
              }`}
            >
              <div className="space-y-1">
                <div className="flex flex-wrap items-center gap-2">
                  {!n.isRead && <span className="w-2 h-2 rounded-full bg-indigo-600" />}
                  <span className="font-semibold text-slate-900 text-sm">{n.title}</span>
                  <StatusBadge value={n.severity} />
                  <span className="text-xs text-slate-400">{n.type?.replace(/_/g, ' ')}</span>
                </div>
                <p className="text-sm text-slate-700">{n.message}</p>
              </div>
              {!n.isRead && (
                <button
                  onClick={() => markRead(n.id)}
                  className="shrink-0 px-3 py-1.5 text-xs font-medium bg-white border border-slate-300 hover:bg-slate-50 rounded-lg text-slate-700"
                >
                  Mark Read
                </button>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
