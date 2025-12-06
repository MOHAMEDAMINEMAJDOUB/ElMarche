import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class OrderService {
  constructor(private http: HttpClient) { }

  create(order: any) { return this.http.post(`${environment.apiUrl}/orders`, order); }

  getClientOrders(clientId: any) { return this.http.get(`${environment.apiUrl}/orders/client/${clientId}`); }

  getVendorOrders(vendorId: any) { return this.http.get(`${environment.apiUrl}/orders/vendor/${vendorId}`); }

  getValidatedOrders() { return this.http.get(`${environment.apiUrl}/orders/validated`); }

  validateOrder(id: any, accept: boolean) { return this.http.put(`${environment.apiUrl}/orders/${id}/validate`, { accept }); }

  deliverOrder(id: any) { return this.http.put(`${environment.apiUrl}/orders/${id}/deliver`, {}); }
}
