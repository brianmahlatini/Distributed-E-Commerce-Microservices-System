export type UserRole = 'ADMIN' | 'BUYER' | 'SELLER';

export interface UserSummary {
  id: string;
  name: string;
  email: string;
  role: UserRole;
}

export interface Session {
  token: string;
  user: UserSummary;
}

export interface Product {
  id: string;
  sellerId: string;
  name: string;
  description: string;
  category: string;
  price: number | string;
  imageUrls: string[];
  createdAt?: string;
}

export interface CartItem {
  productId: string;
  productName: string;
  imageUrl: string;
  unitPrice: number | string;
  price: number;
  quantity: number;
}

export interface OrderLine {
  productId: string;
  productName: string;
  imageUrl?: string;
  unitPrice: number | string;
  quantity: number;
}

export interface OrderRecord {
  id: string;
  buyerId: string;
  status: string;
  total: number | string;
  items: OrderLine[];
  createdAt: string;
}

export interface PaymentRecord {
  id: string;
  orderId: string;
  buyerId: string;
  amount: number | string;
  checkoutSessionId?: string;
  checkoutUrl?: string;
  status: string;
  createdAt: string;
}

export interface CheckoutOrderResponse {
  order: OrderRecord;
  checkoutSessionId: string;
  checkoutUrl: string;
}

