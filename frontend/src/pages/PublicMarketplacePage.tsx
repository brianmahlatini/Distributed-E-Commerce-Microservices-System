import { useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { api } from '../api/client';
import { AuthForm } from '../components/AuthForm';
import { ProductGrid } from '../components/ProductGrid';
import { Notice } from '../components/Notice';
import { featuredProducts } from '../data/featuredProducts';
import type { Product } from '../types/domain';

export function PublicMarketplacePage() {
  const navigate = useNavigate();
  const location = useLocation();
  const [products, setProducts] = useState<Product[]>([]);
  const [message, setMessage] = useState('');
  const mode = location.pathname === '/register' ? 'register' : 'login';
  const displayProducts = products.length ? products : featuredProducts;

  useEffect(() => {
    api<Product[]>('/api/products')
      .then(setProducts)
      .catch(error => setMessage(error instanceof Error ? error.message : 'Could not load products'));
  }, []);

  return (
    <main className="public-shell">
      <section className="public-market">
        <div className="public-header">
          <div>
            <h1>Marketplace</h1>
            <p>Browse products before choosing an account.</p>
          </div>
          <button className="primary compact-button" onClick={() => navigate('/register')}>Create account</button>
        </div>
        <Notice>{message}</Notice>
        <ProductGrid products={displayProducts} actionLabel="Login" onAction={() => navigate('/login')} />
      </section>
      <aside className="public-auth">
        <AuthForm mode={mode} message={message} setMessage={setMessage} />
      </aside>
    </main>
  );
}
