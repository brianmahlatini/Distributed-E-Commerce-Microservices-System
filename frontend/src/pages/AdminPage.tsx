import { ShieldCheck } from 'lucide-react';
import { DataTable } from '../components/DataTable';
import { ProductList } from '../components/ProductList';
import type { OrderRecord, PaymentRecord, Product, UserSummary } from '../types/domain';

interface AdminPageProps {
  users: UserSummary[];
  orders: OrderRecord[];
  payments: PaymentRecord[];
  products: Product[];
}

export function AdminPage({ users, orders, payments, products }: AdminPageProps) {
  return (
    <div className="grid admin">
      <section className="panel">
        <h2><ShieldCheck size={20} /> Users</h2>
        <DataTable rows={users as unknown as Record<string, unknown>[]} columns={['name', 'email', 'role']} />
      </section>
      <section className="panel">
        <h2>Orders</h2>
        <DataTable rows={orders as unknown as Record<string, unknown>[]} columns={['id', 'buyerId', 'status', 'total']} />
      </section>
      <section className="panel">
        <h2>Payments</h2>
        <DataTable rows={payments as unknown as Record<string, unknown>[]} columns={['orderId', 'amount', 'status']} />
      </section>
      <section className="panel">
        <h2>Catalog</h2>
        <ProductList products={products} compact />
      </section>
    </div>
  );
}

