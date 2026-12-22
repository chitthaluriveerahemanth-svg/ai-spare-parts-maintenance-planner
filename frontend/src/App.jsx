import React, { useEffect, useState } from 'react';
import {
  LayoutDashboard, Cpu, Package, TrendingUp, Activity, ClipboardList,
  Truck, Bell, FileBarChart2, LogOut, Factory, Menu, X
} from 'lucide-react';
import { AuthProvider, useAuth } from './context/AuthContext';
import api from './api/client';
import { Toast } from './components/UI';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import MachinesPage from './pages/MachinesPage';
import SparePartsPage from './pages/SparePartsPage';
import DemandForecastingPage from './pages/DemandForecastingPage';
import MaintenancePriorityPage from './pages/MaintenancePriorityPage';
import WorkOrdersPage from './pages/WorkOrdersPage';
import SuppliersPage from './pages/SuppliersPage';
import NotificationsPage from './pages/NotificationsPage';
import ReportsPage from './pages/ReportsPage';

const NAV_ITEMS = [
  { id: 'dashboard', label: 'Dashboard', icon: LayoutDashboard, roles: ['ADMIN', 'MAINTENANCE_STAFF'] },
  { id: 'machines', label: 'Machines & Assets', icon: Cpu, roles: ['ADMIN', 'MAINTENANCE_STAFF'] },
  { id: 'spare-parts', label: 'Spare Parts & Stock', icon: Package, roles: ['ADMIN', 'MAINTENANCE_STAFF'] },
  { id: 'forecasting', label: 'AI Demand Forecast', icon: TrendingUp, roles: ['ADMIN'] },
  { id: 'priority', label: 'AI Maint. Priority', icon: Activity, roles: ['ADMIN', 'MAINTENANCE_STAFF'] },
  { id: 'work-orders', label: 'Work Orders', icon: ClipboardList, roles: ['ADMIN', 'MAINTENANCE_STAFF'] },
  { id: 'suppliers', label: 'Suppliers', icon: Truck, roles: ['ADMIN'] },
  { id: 'notifications', label: 'Alerts & Notices', icon: Bell, roles: ['ADMIN', 'MAINTENANCE_STAFF'] },
  { id: 'reports', label: 'Reports & Export', icon: FileBarChart2, roles: ['ADMIN'] },
];

function MainShell() {
  const { user, logout } = useAuth();
  const [activeTab, setActiveTab] = useState('dashboard');
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);
  const [toast, setToast] = useState(null);

  const showToast = (message, type = 'info') => {
    setToast({ message, type });
    setTimeout(() => setToast(null), 4000);
  };

  const fetchUnread = async () => {
    try {
      const res = await api.get('/notifications/unread-count');
      setUnreadCount(res.data?.unreadCount || 0);
    } catch {
      // ignore background poll errors
    }
  };

  useEffect(() => {
    if (user) {
      fetchUnread();
    }
  }, [user]);

  if (!user) return <LoginPage />;

  const visibleNav = NAV_ITEMS.filter((item) => item.roles.includes(user.role));
  const currentNav = visibleNav.find((i) => i.id === activeTab) || visibleNav[0];

  const renderPage = () => {
    switch (activeTab) {
      case 'dashboard': return <DashboardPage showToast={showToast} onNavigate={setActiveTab} />;
      case 'machines': return <MachinesPage showToast={showToast} />;
      case 'spare-parts': return <SparePartsPage showToast={showToast} />;
      case 'forecasting': return <DemandForecastingPage showToast={showToast} />;
      case 'priority': return <MaintenancePriorityPage showToast={showToast} onNavigate={setActiveTab} />;
      case 'work-orders': return <WorkOrdersPage showToast={showToast} />;
      case 'suppliers': return <SuppliersPage showToast={showToast} />;
      case 'notifications': return <NotificationsPage showToast={showToast} onUnreadChange={fetchUnread} />;
      case 'reports': return <ReportsPage showToast={showToast} />;
      default: return <DashboardPage showToast={showToast} onNavigate={setActiveTab} />;
    }
  };

  return (
    <div className="min-h-screen flex bg-slate-50">
      {/* Mobile overlay */}
      {sidebarOpen && (
        <div onClick={() => setSidebarOpen(false)} className="fixed inset-0 bg-slate-900/50 z-30 lg:hidden" />
      )}

      {/* Sidebar */}
      <aside className={`fixed lg:static inset-y-0 left-0 z-40 w-64 bg-slate-900 text-slate-300 flex flex-col transition-transform duration-200 ${sidebarOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'}`}>
        <div className="h-16 px-5 flex items-center justify-between border-b border-slate-800">
          <div className="flex items-center gap-2.5 text-white">
            <div className="p-1.5 bg-indigo-600 rounded-lg">
              <Factory className="w-5 h-5" />
            </div>
            <div>
              <div className="text-sm font-bold leading-tight">SmartFactory AI</div>
              <div className="text-[11px] text-slate-400">Industrial Planner</div>
            </div>
          </div>
          <button onClick={() => setSidebarOpen(false)} className="lg:hidden text-slate-400 hover:text-white">
            <X className="w-5 h-5" />
          </button>
        </div>

        <nav className="flex-1 px-3 py-4 space-y-1 overflow-y-auto">
          {visibleNav.map((item) => {
            const Icon = item.icon;
            const active = activeTab === item.id;
            return (
              <button
                key={item.id}
                onClick={() => { setActiveTab(item.id); setSidebarOpen(false); }}
                className={`w-full flex items-center justify-between px-3.5 py-2.5 rounded-lg text-sm font-medium transition ${
                  active
                    ? 'bg-indigo-600 text-white shadow-sm'
                    : 'text-slate-300 hover:bg-slate-800 hover:text-white'
                }`}
              >
                <span className="flex items-center gap-3">
                  <Icon className="w-4 h-4 shrink-0" />
                  {item.label}
                </span>
                {item.id === 'notifications' && unreadCount > 0 && (
                  <span className="px-2 py-0.5 text-[11px] font-bold bg-red-500 text-white rounded-full">
                    {unreadCount}
                  </span>
                )}
              </button>
            );
          })}
        </nav>

        <div className="p-4 border-t border-slate-800">
          <div className="flex items-center justify-between">
            <div className="min-w-0">
              <div className="text-sm font-semibold text-white truncate">{user.fullName}</div>
              <div className="text-xs text-slate-400 truncate">{user.role.replace('_', ' ')}</div>
            </div>
            <button
              onClick={logout}
              title="Sign out"
              className="p-2 text-slate-400 hover:text-white hover:bg-slate-800 rounded-lg transition"
            >
              <LogOut className="w-4 h-4" />
            </button>
          </div>
        </div>
      </aside>

      {/* Main Content */}
      <div className="flex-1 flex flex-col min-w-0">
        <header className="h-16 bg-white border-b border-slate-200 px-4 sm:px-6 flex items-center justify-between sticky top-0 z-20">
          <div className="flex items-center gap-3">
            <button onClick={() => setSidebarOpen(true)} className="lg:hidden p-1.5 text-slate-600 hover:bg-slate-100 rounded-lg">
              <Menu className="w-5 h-5" />
            </button>
            <h1 className="text-lg font-bold text-slate-900">{currentNav?.label}</h1>
          </div>

          <div className="flex items-center gap-4">
            <span className="hidden sm:inline-flex items-center px-2.5 py-1 rounded-full text-xs font-semibold bg-indigo-50 text-indigo-700 border border-indigo-200">
              {user.role === 'ADMIN' ? 'Plant Admin' : 'Maintenance Staff'}
            </span>
            <button
              onClick={() => setActiveTab('notifications')}
              className="relative p-2 text-slate-500 hover:text-slate-700 hover:bg-slate-100 rounded-lg"
            >
              <Bell className="w-5 h-5" />
              {unreadCount > 0 && (
                <span className="absolute top-1 right-1 w-2 h-2 bg-red-500 rounded-full" />
              )}
            </button>
          </div>
        </header>

        <main className="flex-1 p-4 sm:p-6 max-w-7xl w-full mx-auto">
          {renderPage()}
        </main>
      </div>

      <Toast toast={toast} onDismiss={() => setToast(null)} />
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <MainShell />
    </AuthProvider>
  );
}
