import { useCallback, useEffect, useState } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { api } from './api/client';
import { Metric } from './components/Metric';
import { Notice } from './components/Notice';
import { useAuth } from './context/AuthContext';
import { DashboardLayout } from './layouts/DashboardLayout';
import { AdminPage } from './pages/AdminPage';
import { BuyerPage } from './pages/BuyerPage';
import { DashboardPage } from './pages/DashboardPage';
import { PublicMarketplacePage } from './pages/PublicMarketplacePage';
import { SellerPage } from './pages/SellerPage';
import type { CartItem, OrderRecord, PaymentRecord, Product, UserSummary } from './types/domain';

export function App() {
  const { session } = useAuth();
  const [products, setProducts] = useState<Product[]>([]);
  const [orders, setOrders] = useState<OrderRecord[]>([]);
  const [users, setUsers] = useState<UserSummary[]>([]);
  const [payments, setPayments] = useState<PaymentRecord[]>([]);
  const [cart, setCart] = useState<CartItem[]>([]);
  const [message, setMessage] = useState('');
  const role = session?.user.role;

  const load = useCallback(async () => {
    const productData = await api<Product[]>('/api/products');
    setProducts(productData);

    if (!session) return;
    if (role === 'BUYER' || role === 'ADMIN') {
      setOrders(await api<OrderRecord[]>(role === 'ADMIN' ? '/api/orders' : '/api/orders/mine'));
    }
    if (role === 'ADMIN') {
      setUsers(await api<UserSummary[]>('/api/users'));
      setPayments(await api<PaymentRecord[]>('/api/payments'));
    }
  }, [role, session]);

  useEffect(() => {
    load().catch(error => setMessage(error instanceof Error ? error.message : 'Could not load dashboard data'));
  }, [load]);

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    const payment = params.get('payment');
    if (payment === 'success') setMessage('Stripe payment received. Order status will update after the webhook is processed.');
    if (payment === 'cancelled') setMessage('Stripe checkout was cancelled.');
  }, []);

  function pageTitle() {
    if (role === 'SELLER') return 'Seller Workspace';
    if (role === 'ADMIN') return 'Admin Console';
    return 'Marketplace';
  }

  const dashboardShell = (
    <main className="workspace">
      <div className="topbar">
        <div>
          <h1>{pageTitle()}</h1>
          <p>{new Date().toLocaleDateString(undefined, { weekday: 'long', month: 'short', day: 'numeric' })}</p>
        </div>
        <div className="stat-strip">
          <Metric label="Products" value={products.length} />
          <Metric label="Orders" value={orders.length} />
          {role === 'BUYER' && <Metric label="Cart" value={cart.length} />}
        </div>
      </div>
      <Notice>{message}</Notice>
      <Routes>
        <Route index element={<DashboardPage />} />
        <Route path="seller" element={role === 'SELLER' ? <SellerPage products={products} reload={load} setMessage={setMessage} /> : <Navigate to="/dashboard" replace />} />
        <Route path="buyer" element={role === 'BUYER' ? <BuyerPage products={products} cart={cart} setCart={setCart} reload={load} setMessage={setMessage} /> : <Navigate to="/dashboard" replace />} />
        <Route path="admin" element={role === 'ADMIN' ? <AdminPage users={users} orders={orders} payments={payments} products={products} /> : <Navigate to="/dashboard" replace />} />
      </Routes>
    </main>
  );

  return (
    <Routes>
      <Route path="/" element={session ? <Navigate to="/dashboard" replace /> : <PublicMarketplacePage />} />
      <Route path="/login" element={session ? <Navigate to="/dashboard" replace /> : <PublicMarketplacePage />} />
      <Route path="/register" element={session ? <Navigate to="/dashboard" replace /> : <PublicMarketplacePage />} />
      <Route path="/dashboard/*" element={<DashboardLayout onRefresh={() => load().catch(error => setMessage(error instanceof Error ? error.message : 'Refresh failed'))} />}>
        <Route path="*" element={dashboardShell} />
      </Route>
    </Routes>
  );
}

