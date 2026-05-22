import type { Product } from '../types/domain';

export const featuredProducts: Product[] = [
  {
    id: 'featured-headphones',
    sellerId: 'system',
    name: 'Wireless Headphones',
    description: 'Noise cancelling over-ear headphones with long battery life.',
    category: 'Audio',
    price: 129.99,
    imageUrls: ['https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=900&q=80']
  },
  {
    id: 'featured-sneakers',
    sellerId: 'system',
    name: 'Runner Sneakers',
    description: 'Lightweight everyday sneakers built for comfort and city wear.',
    category: 'Footwear',
    price: 89.5,
    imageUrls: ['https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80']
  },
  {
    id: 'featured-camera',
    sellerId: 'system',
    name: 'Mirrorless Camera',
    description: 'Compact creator camera with sharp stills and clean video output.',
    category: 'Electronics',
    price: 699,
    imageUrls: ['https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&w=900&q=80']
  },
  {
    id: 'featured-watch',
    sellerId: 'system',
    name: 'Smart Watch',
    description: 'Fitness tracking, notifications, and all-day battery in one device.',
    category: 'Wearables',
    price: 199,
    imageUrls: ['https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=900&q=80']
  }
];

