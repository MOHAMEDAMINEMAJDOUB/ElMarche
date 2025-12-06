import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ProductService {
  constructor(private http: HttpClient) { }

  list() {
    return this.http.get(`${environment.apiUrl}/products`);
  }

  create(product: any) {
    return this.http.post(`${environment.apiUrl}/products`, product);
  }

  update(id: any, product: any) {
    return this.http.put(`${environment.apiUrl}/products/${id}`, product);
  }

  delete(id: any) {
    return this.http.delete(`${environment.apiUrl}/products/${id}`);
  }
}
