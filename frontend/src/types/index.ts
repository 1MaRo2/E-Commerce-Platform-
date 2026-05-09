export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: 'USER' | 'ADMIN' | 'SELLER';
  walletBalance: number;
}

export interface Seller {
  id: number;
  storeName: string;
  description: string;
  logoUrl: string;
  verified: boolean;
  totalSales: number;
}

export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  stock: number;
  category: Category | null;
  seller: Seller | null;
  images: string[];
  isDigital: boolean;
  active: boolean;
  averageRating: number | null;
  reviewCount: number;
  createdAt: string;
}

export interface Review {
  id: number;
  userId: number;
  userName: string;
  rating: number;
  comment: string;
  verifiedPurchase: boolean;
  createdAt: string;
}

export interface WishlistItem {
  id: number;
  product: Product;
  createdAt: string;
}

export interface CouponResponse {
  code: string;
  discountValue: number;
  discountType: string;
  discountAmount: number;
  newTotal: number;
}

export interface Category {
  id: number;
  name: string;
  slug: string;
}

export interface CartItem {
  id: number;
  product: Product;
  quantity: number;
  subtotal: number;
}

export interface Cart {
  id: number;
  items: CartItem[];
  total: number;
}

export interface Order {
  id: number;
  total: number;
  status: 'PENDING' | 'PROCESSING' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED' | 'REFUNDED';
  orderType: 'PHYSICAL' | 'DIGITAL' | 'MIXED';
  items: OrderItem[];
  createdAt: string;
  updatedAt: string;
}

export interface OrderItem {
  id: number;
  product: Product;
  quantity: number;
  price: number;
}

export interface Transaction {
  id: number;
  type: 'CREDIT' | 'DEBIT';
  amount: number;
  description: string;
  createdAt: string;
}

export interface AuthResponse {
  token: string;
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: 'USER' | 'ADMIN' | 'SELLER';
  walletBalance: number;
  seller?: Seller;
}

export interface PageResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  number: number;
  size: number;
}
