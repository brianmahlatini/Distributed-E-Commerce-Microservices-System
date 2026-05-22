import { LogOut, RefreshCw, UserRound } from 'lucide-react';
import { Navigate, Outlet } from 'react-router-dom';
import { Brand } from '../components/Brand';
import { useAuth } from '../context/AuthContext';

interface DashboardLayoutProps {
  onRefresh: () => void;
}

export function DashboardLayout({ onRefresh }: DashboardLayoutProps) {
  const { session, logout } = useAuth();

  if (!session) {
    return <Navigate to="/login" replace />;
  }

  return (
    <div className="app">
      <aside className="sidebar">
        <Brand subtitle={session.user.role} />
        <div className="profile">
          <UserRound size={18} />
          <div>
            <strong>{session.user.name}</strong>
            <span>{session.user.email}</span>
          </div>
        </div>
        <button className="ghost" onClick={onRefresh}>
          <RefreshCw size={16} /> Refresh
        </button>
        <button className="ghost" onClick={logout}>
          <LogOut size={16} /> Sign out
        </button>
      </aside>
      <Outlet />
    </div>
  );
}

