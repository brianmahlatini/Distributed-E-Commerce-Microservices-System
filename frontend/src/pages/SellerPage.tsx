import { useState, type FormEvent } from 'react';
import { PackagePlus, Upload } from 'lucide-react';
import { api } from '../api/client';
import { ProductList } from '../components/ProductList';
import type { Product } from '../types/domain';

interface SellerPageProps {
  products: Product[];
  reload: () => Promise<void>;
  setMessage: (message: string) => void;
}

export function SellerPage({ products, reload, setMessage }: SellerPageProps) {
  const [product, setProduct] = useState({ name: '', category: '', description: '', price: '', initialStock: 10 });
  const [selectedProduct, setSelectedProduct] = useState('');
  const [file, setFile] = useState<File | null>(null);

  async function createProduct(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    try {
      await api<Product>('/api/products', { method: 'POST', body: JSON.stringify({ ...product, price: Number(product.price), initialStock: Number(product.initialStock) }) });
      setProduct({ name: '', category: '', description: '', price: '', initialStock: 10 });
      await reload();
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Could not create product');
    }
  }

  async function uploadImage(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!selectedProduct || !file) return;
    const data = new FormData();
    data.append('file', file);
    try {
      await api<Product>(`/api/products/${selectedProduct}/images`, { method: 'POST', body: data });
      setFile(null);
      await reload();
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Could not upload image');
    }
  }

  return (
    <div className="grid two">
      <section className="panel">
        <h2><PackagePlus size={20} /> Product</h2>
        <form className="form" onSubmit={createProduct}>
          <input placeholder="Name" value={product.name} onChange={event => setProduct({ ...product, name: event.target.value })} required />
          <input placeholder="Category" value={product.category} onChange={event => setProduct({ ...product, category: event.target.value })} required />
          <textarea placeholder="Description" value={product.description} onChange={event => setProduct({ ...product, description: event.target.value })} required />
          <div className="inline">
            <input placeholder="Price" type="number" min="0.01" step="0.01" value={product.price} onChange={event => setProduct({ ...product, price: event.target.value })} required />
            <input placeholder="Stock" type="number" min="0" value={product.initialStock} onChange={event => setProduct({ ...product, initialStock: Number(event.target.value) })} required />
          </div>
          <button className="primary" type="submit">Publish</button>
        </form>
      </section>

      <section className="panel">
        <h2><Upload size={20} /> Images</h2>
        <form className="form" onSubmit={uploadImage}>
          <select value={selectedProduct} onChange={event => setSelectedProduct(event.target.value)} required>
            <option value="">Choose product</option>
            {products.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}
          </select>
          <input type="file" accept="image/*" onChange={event => setFile(event.target.files?.[0] ?? null)} required />
          <button className="primary" type="submit">Upload</button>
        </form>
        <ProductList products={products} compact />
      </section>
    </div>
  );
}

