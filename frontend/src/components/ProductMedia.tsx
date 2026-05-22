import type { Product } from '../types/domain';

interface ProductMediaProps {
  product: Pick<Product, 'name' | 'category' | 'imageUrls'>;
}

export function ProductMedia({ product }: ProductMediaProps) {
  const images = product.imageUrls || [];
  return (
    <div className="product-media">
      <div className="product-image">
        {images[0] ? <img src={images[0]} alt={product.name} /> : <span>{product.category}</span>}
      </div>
      {images.length > 1 && (
        <div className="image-strip">
          {images.slice(0, 4).map(url => <img key={url} src={url} alt={product.name} />)}
        </div>
      )}
    </div>
  );
}

export function ProductThumb({ product }: { product: Pick<Product, 'name' | 'imageUrls'> }) {
  const image = product.imageUrls?.[0];
  return (
    <div className="thumb">
      {image ? <img src={image} alt={product.name} /> : <span>{product.name?.slice(0, 1) || 'P'}</span>}
    </div>
  );
}

