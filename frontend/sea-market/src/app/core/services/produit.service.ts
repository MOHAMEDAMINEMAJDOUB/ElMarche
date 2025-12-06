import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface Produit {
  numPd?: number;
  type: string;
  prix: number;
  unite?: string; // Unit for component creation
  dateProduction?: Date;
  etat?: string;
  agentVendeur?: {
    id: number;
    nom: string;
    prenom: string;
  };
}

@Injectable({
  providedIn: 'root'
})
export class ProduitService {
  private apiUrl = `${environment.apiUrl}/produits`;

  constructor(private http: HttpClient) { }

  getAllProduits(): Observable<Produit[]> {
    return this.http.get<Produit[]>(this.apiUrl).pipe(
      catchError(error => {
        console.error('Error fetching produits:', error);
        return throwError(() => error);
      })
    );
  }

  getProduitById(id: number): Observable<Produit> {
    return this.http.get<Produit>(`${this.apiUrl}/${id}`).pipe(
      catchError(error => {
        console.error('Error fetching produit:', error);
        return throwError(() => error);
      })
    );
  }

  getProduitsByType(type: string): Observable<Produit[]> {
    return this.http.get<Produit[]>(`${this.apiUrl}/type/${type}`).pipe(
      catchError(error => {
        console.error('Error fetching produits by type:', error);
        return throwError(() => error);
      })
    );
  }

  createProduit(produit: Produit, agentId: number): Observable<Produit> {
    const createRequest = {
      agentId: agentId,
      type: produit.type,
      prix: produit.prix,
      unite: produit.unite || 'kg',
      etat: produit.etat || null
    };
    return this.http.post<Produit>(`${this.apiUrl}/create`, createRequest).pipe(
      catchError(error => {
        console.error('Error creating produit:', error);
        return throwError(() => error);
      })
    );
  }

  updateProduit(id: number, produit: Produit): Observable<Produit> {
    return this.http.put<Produit>(`${this.apiUrl}/${id}`, produit).pipe(
      catchError(error => {
        console.error('Error updating produit:', error);
        return throwError(() => error);
      })
    );
  }

  deleteProduit(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(
      catchError(error => {
        console.error('Error deleting produit:', error);
        return throwError(() => error);
      })
    );
  }

  getUniqueCategories(): Observable<string[]> {
    return new Observable(observer => {
      this.getAllProduits().subscribe({
        next: (produits) => {
          const categories = [...new Set(produits.map(p => p.type).filter(Boolean))];
          observer.next(categories);
          observer.complete();
        },
        error: (error) => observer.error(error)
      });
    });
  }
}
