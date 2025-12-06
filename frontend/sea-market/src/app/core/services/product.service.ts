import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ProductService {
  constructor(private http: HttpClient) { }

  list() {
    const url = `${environment.apiUrl}/produits/with-images`;
    console.log('🌐 ProductService.list() called');
    console.log('🔗 Full URL:', url);
    return this.http.get(url);
  }

  // Get all available products with quantity > 0 (no pagination)
  getAvailableProducts() {
    const url = `${environment.apiUrl}/produits/available-with-stock`;
    console.log('🌐 ProductService.getAvailableProducts() called');
    console.log('🔗 Full URL:', url);
    console.log('🌍 Environment API URL:', environment.apiUrl);
    return this.http.get(url);
  }

  // Get products with pagination
  getProductsPaginated(page: number = 0, size: number = 6) {
    const url = `${environment.apiUrl}/produits/with-images`;
    const params = { page: page.toString(), size: size.toString() };
    console.log('🌐 ProductService.getProductsPaginated() called', { page, size });
    return this.http.get(url, { params });
  }

  // Get products with stock information (fallback to all components if available endpoint fails)
  listWithStock() {
    // Try the available endpoint first, fallback to all components
    return this.http.get(`${environment.apiUrl}/components/available`);
  }

  // Alternative method to get all components (working endpoint)
  getAllComponents() {
    return this.http.get(`${environment.apiUrl}/components`);
  }

  create(product: any) {
    return this.http.post(`${environment.apiUrl}/produits`, product);
  }

  update(id: any, product: any) {
    return this.http.put(`${environment.apiUrl}/produits/${id}`, product);
  }

  delete(id: any) {
    return this.http.delete(`${environment.apiUrl}/produits/${id}`);
  }

  // Get total count for pagination
  getTotalProductsCount() {
    return this.http.get(`${environment.apiUrl}/produits/count`);
  }

  // Pack management methods
  createPack(packData: any) {
    const url = `${environment.apiUrl}/produits/packs/create`;
    const requestBody = {
      type: packData.type,
      prix: packData.prix,
      description: packData.description || '',
      stockQuantity: packData.stockQuantity,
      components: packData.components, // Array of {especeId, quantity, unite}
      agentId: packData.agentId
    };

    return this.http.post(url, requestBody);
  }  getAvailablePacksWithDetails() {
    return this.http.get(`${environment.apiUrl}/packs/available-with-details`);
  }

  getPackDetails(packId: number) {
    return this.http.get(`${environment.apiUrl}/packs/${packId}/details`);
  }

  updatePackEspecies(packId: number, especeIds: number[]) {
    return this.http.put(`${environment.apiUrl}/packs/${packId}/especies`, especeIds);
  }

  getAllPacks() {
    return this.http.get(`${environment.apiUrl}/packs/all`);
  }

  getSingleSpeciesProducts() {
    return this.http.get(`${environment.apiUrl}/packs/single-species`);
  }

  updateProductStock(productId: number, stockQuantity: number) {
    const params = new URLSearchParams();
    params.append('stockQuantity', stockQuantity.toString());
    return this.http.put(`${environment.apiUrl}/packs/${productId}/stock?${params.toString()}`, {});
  }
}
