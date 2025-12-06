import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class OrderService {
  constructor(private http: HttpClient) { }

  // Create order from cart
  createFromCart(orderData: any) {
    return this.http.post(`${environment.apiUrl}/commandes/frontend`, orderData);
  }

  // Create simple order
  create(order: any) {
    return this.http.post(`${environment.apiUrl}/commandes`, order);
  }

  // Get client orders
  getClientOrders(clientId: any) {
    return this.http.get(`${environment.apiUrl}/commandes/client/${clientId}`);
  }

  // Get vendor orders
  getVendorOrders(vendorId: any) {
    return this.http.get(`${environment.apiUrl}/commandes/vendor/${vendorId}/pending`);
  }

  // Get pending orders
  getPendingOrders() {
    const url = `${environment.apiUrl}/commandes/pending`;
    console.log('🌐 OrderService.getPendingOrders() called');
    console.log('🔗 Full URL:', url);
    console.log('🔧 HttpClient instance:', this.http);

    const request = this.http.get(url);
    console.log('📡 HTTP request created:', request);
    return request;
  }

  // Get all orders
  getAllOrders() {
    return this.http.get(`${environment.apiUrl}/commandes`);
  }

  // Confirm order (vendor)
  confirmOrder(id: any, vendorId: any, notes?: string) {
    return this.http.put(`${environment.apiUrl}/commandes/${id}/confirm`, {
      vendeurId: vendorId,
      notes: notes || ''
    });
  }

  // Legacy methods for compatibility
  getValidatedOrders() {
    return this.http.get(`${environment.apiUrl}/commandes/ready-for-delivery`);
  }

  validateOrder(id: any, accept: boolean) {
    if (accept) {
      // For now, we'll use confirm endpoint - you may need to adjust based on your needs
      return this.confirmOrder(id, 1, 'Validated from frontend');
    } else {
      return this.http.put(`${environment.apiUrl}/commandes/${id}/cancel`, { reason: 'Rejected by vendor' });
    }
  }

  deliverOrder(id: any) {
    return this.http.patch(`${environment.apiUrl}/commandes/${id}/deliver`, {});
  }

  // Cancel order
  cancelOrder(id: any, reason?: string) {
    return this.http.put(`${environment.apiUrl}/commandes/${id}/cancel`, {
      reason: reason || 'Annulé par le vendeur'
    });
  }

  // Assign deliverer to order
  assignDeliverer(orderId: any, delivererId: any) {
    return this.http.patch(`${environment.apiUrl}/commandes/${orderId}/assign-livreur/${delivererId}`, {});
  }

  // Unassign deliverer from order
  unassignDeliverer(orderId: any) {
    return this.http.patch(`${environment.apiUrl}/commandes/${orderId}/unassign-livreur`, {});
  }
}
