import { ProductMedia } from './ProductMedia';
import type { Product } from '../types/domain';

interface ProductGridProps {
  products: Product[];
  actionLabel?: string;
  onAction?: (product: Product) => void;
}

export function ProductGrid({ products, actionLabel, onAction }: ProductGridProps) {
  return (
    <section className="catalog">
      {products.map(product => (
        <article className="product-card" key={product.id}>
          <ProductMedia product={product} />
          <div className="product-body">
            <span>{product.category}</span>
            <h3>{product.name}</h3>
            <p>{product.description}</p>
            <div className="product-actions">
              <strong>${Number(product.price).toFixed(2)}</strong>
              {actionLabel && onAction && <button onClick={() => onAction(product)}>{actionLabel}</button>}
            </div>
          </div>
        </article>
      ))}
    </section>
  );
}

