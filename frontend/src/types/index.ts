// ─── Auth ───────────────────────────────────────────────────────────────────

export type Role = "OWNER" | "SALES_USER";

export interface AuthUser {
  id: number;
  username: string;
  role: Role;
  token: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  id: number;
  username: string;
  role: Role;
}

// ─── Products ────────────────────────────────────────────────────────────────

export interface ProductData {
  id: number;
  name: string;
  sku: string;
  price: number;
  count: number;
  imageUrl?: string;
}

export interface CreateProductRequest {
  name: string;
  sku: string;
  price: number;
  count: number;
}

// ─── Sales ───────────────────────────────────────────────────────────────────

export interface SaleResponse {
  id: number;
  productId: number;
  productName: string;
  userId: number;
  username: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
  saleDate: string;
}

export interface CreateSaleRequest {
  productId: number;
  quantity: number;
  userId: number;
}

// ─── Users ───────────────────────────────────────────────────────────────────

export interface UserResponse {
  id: number;
  username: string;
  role: Role;
  imageUrl?: string;
  enabled: boolean;
}

export interface CreateUserRequest {
  username: string;
  password: string;
}

export interface UserStatusRequest {
  enabled: boolean;
}

// ─── Dashboard ───────────────────────────────────────────────────────────────

export interface DashboardResponse {
  currentMonthSalesCount: number;
  currentMonthRevenue: number;
  totalProdCount: number;
}

// ─── Pagination ──────────────────────────────────────────────────────────────

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}
