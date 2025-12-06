import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface StockComponent {
  idSerie?: number;
  unite: string;
  qte?: number;
  espece?: {
    idEspece?: number;
    nomEspece?: string;
    designation?: string;
    famille?: string;
  };
  produit?: {
    numPd?: number;
    nomPd?: string;
    type: string; // Product designation
    prix?: number;
    etat?: string;
  };
}

@Injectable({ providedIn: 'root' })
export class ComponentService {
  private httpOptions = {
    headers: new HttpHeaders({
      'Content-Type': 'application/json'
    })
  };

  constructor(private http: HttpClient) { }

  getAllComponents(): Observable<StockComponent[]> {
    return this.http.get<StockComponent[]>(`${environment.apiUrl}/components`);
  }

  getComponentById(id: number): Observable<StockComponent> {
    return this.http.get<StockComponent>(`${environment.apiUrl}/components/${id}`);
  }

  createComponent(component: StockComponent): Observable<StockComponent> {
    return this.http.post<StockComponent>(`${environment.apiUrl}/components/create`, component, this.httpOptions);
  }

  updateComponent(id: number, component: StockComponent): Observable<StockComponent> {
    return this.http.put<StockComponent>(`${environment.apiUrl}/components/${id}`, component, this.httpOptions);
  }

  updateQuantity(id: number, quantity: number): Observable<StockComponent> {
    return this.http.patch<StockComponent>(`${environment.apiUrl}/components/${id}/quantity`,
      { qte: quantity }, this.httpOptions);
  }

  deleteComponent(id: number): Observable<any> {
    return this.http.delete(`${environment.apiUrl}/components/${id}`);
  }
}
