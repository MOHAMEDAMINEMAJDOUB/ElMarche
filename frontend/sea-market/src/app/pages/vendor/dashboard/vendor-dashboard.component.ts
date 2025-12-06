import { Component } from '@angular/core';

@Component({
  selector: 'app-vendor-dashboard',
  template: `
    <div class="container">
      <div class="row mb-4">
        <div class="col-12">
          <div class="card bg-success text-white">
            <div class="card-body text-center py-5">
              <i class="fas fa-store fa-4x mb-3"></i>
              <h2 class="fw-bold">Espace Vendeur</h2>
              <p class="lead">Gérez vos produits et commandes</p>
            </div>
          </div>
        </div>
      </div>

      <div class="row g-4">
        <div class="col-md-4">
          <div class="card h-100 border-0 shadow">
            <div class="card-body text-center p-4">
              <i class="fas fa-tags fa-3x text-info mb-3"></i>
              <h5 class="card-title">Espèces</h5>
              <p class="text-muted">Gérez les catégories de produits</p>
              <a routerLink="/vendor/especes" class="btn btn-info">Gérer les espèces</a>
            </div>
          </div>
        </div>

        <div class="col-md-4">
          <div class="card h-100 border-0 shadow">
            <div class="card-body text-center p-4">
              <i class="fas fa-fish fa-3x text-primary mb-3"></i>
              <h5 class="card-title">Mes Produits</h5>
              <p class="text-muted">Gérez votre catalogue de produits</p>
              <a routerLink="/vendor/products" class="btn btn-primary">Gérer les produits</a>
            </div>
          </div>
        </div>

        <div class="col-md-4">
          <div class="card h-100 border-0 shadow">
            <div class="card-body text-center p-4">
              <i class="fas fa-clipboard-list fa-3x text-warning mb-3"></i>
              <h5 class="card-title">Commandes</h5>
              <p class="text-muted">Traitez les commandes clients</p>
              <a routerLink="/vendor/orders" class="btn btn-warning">Voir les commandes</a>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  standalone: false
})
export class VendorDashboardComponent { }
