import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export function DashboardPage() {
  const { session } = useAuth();
  if (!session) return <Navigate to="/login" replace />;
  if (session.user.role === 'SELLER') return <Navigate to="/dashboard/seller" replace />;
  if (session.user.role === 'ADMIN') return <Navigate to="/dashboard/admin" replace />;
  return <Navigate to="/dashboard/buyer" replace />;
}

