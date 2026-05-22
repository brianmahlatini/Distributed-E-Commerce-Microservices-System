import { useMemo, type Dispatch, type SetStateAction } from 'react';
import { ShoppingCart } from 'lucide-react';
import { api } from '../api/client';
import { ProductGrid } from '../components/ProductGrid';
import { ProductThumb } from '../components/ProductMedia';
import type { CartItem, CheckoutOrderResponse, Product } from '../types/domain';

interface BuyerPageProps {
  products: Product[];
  cart: CartItem[];
  setCart: Dispatch<SetStateAction<CartItem[]>>;
  reload: () => Promise<void>;
  setMessage: (message: string) => void;
}

export function BuyerPage({ products, cart, setCart, reload, setMessage }: BuyerPageProps) {
  const total = useMemo(() => cart.reduce((sum, item) => sum + item.price * item.quantity, 0), [cart]);

  function add(product: Product) {
    setCart(current => {
      const existing = current.find(item => item.productId === product.id);
      if (existing) {
        return current.map(item => item.productId === product.id ? { ...item, quantity: item.quantity + 1 } : item);
      }
      return [...current, { productId: product.id, productName: product.name, imageUrl: product.imageUrls?.[0] || '', unitPrice: product.price, price: Number(product.price), quantity: 1 }];
    });
  }

  async function checkout() {
    try {
      const checkoutResponse = await api<CheckoutOrderResponse>('/api/orders', { method: 'POST', body: JSON.stringify({ items: cart }) });
      setCart([]);
      if (checkoutResponse.checkoutUrl) {
        window.location.href = checkoutResponse.checkoutUrl;
        return;
      }
      setMessage('Order created, but Stripe did not return a checkout URL.');
      await reload();
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Checkout failed');
    }
  }

  return (
    <div className="grid buyer">
      <ProductGrid products={products} actionLabel="Add" onAction={add} />
      <section className="panel checkout">
        <h2><ShoppingCart size={20} /> Cart</h2>
        {cart.map(item => (
          <div className="cart-row" key={item.productId}>
            <ProductThumb product={{ name: item.productName, imageUrls: item.imageUrl ? [item.imageUrl] : [] }} />
            <span>{item.productName}</span>
            <strong>{item.quantity}</strong>
          </div>
        ))}
        <div className="total">${total.toFixed(2)}</div>
        <button className="primary" disabled={!cart.length} onClick={checkout}>Checkout</button>
      </section>
    </div>
  );
}
