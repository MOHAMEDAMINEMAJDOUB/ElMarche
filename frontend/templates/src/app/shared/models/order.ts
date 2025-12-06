export interface OrderItem { productId: number; quantity: number }

export interface Order {
  id?: number;
  clientId: number;
  items: OrderItem[];
  status?: 'PENDING' | 'VALIDATED' | 'IN_DELIVERY' | 'DELIVERED' | 'REFUSED';
  vendorId?: number;
}
