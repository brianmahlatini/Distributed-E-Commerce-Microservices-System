import { ProductThumb } from './ProductMedia';
import type { Product } from '../types/domain';

interface ProductListProps {
  products: Product[];
  compact?: boolean;
}

export function ProductList({ products, compact }: ProductListProps) {
  return (
    <div className={compact ? 'list compact-list' : 'list'}>
      {products.map(product => (
        <div className="list-row" key={product.id}>
          <ProductThumb product={product} />
          <span>{product.name}</span>
          <strong>${Number(product.price).toFixed(2)}</strong>
        </div>
      ))}
    </div>
  );
}

