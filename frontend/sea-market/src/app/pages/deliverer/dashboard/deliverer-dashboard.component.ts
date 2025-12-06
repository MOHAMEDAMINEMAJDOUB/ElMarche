import { Component } from '@angular/core';

@Component({
  selector: 'app-deliverer-dashboard',
  template: `
    <div class="container">
      <div class="row mb-4">
        <div class="col-12">
          <div class="card bg-info text-white">
            <div class="card-body text-center py-5">
              <i class="fas fa-truck fa-4x mb-3"></i>
              <h2 class="fw-bold">Espace Livreur</h2>
              <p class="lead">Gérez vos livraisons et optimisez vos tournées</p>
            </div>
          </div>
        </div>
      </div>

      <div class="row g-4">
        <div class="col-md-6">
          <div class="card h-100 border-0 shadow">
            <div class="card-body text-center p-4">
              <i class="fas fa-clipboard-list fa-3x text-warning mb-3"></i>
              <h5 class="card-title">Commandes à livrer</h5>
              <p class="text-muted">Consultez vos livraisons en attente</p>
              <a routerLink="/deliverer/orders" class="btn btn-warning">Voir les commandes</a>
            </div>
          </div>
        </div>

        <div class="col-md-6">
          <div class="card h-100 border-0 shadow">
            <div class="card-body text-center p-4">
              <i class="fas fa-route fa-3x text-success mb-3"></i>
              <h5 class="card-title">Mes tournées</h5>
              <p class="text-muted">Optimisez vos itinéraires de livraison</p>
              <button class="btn btn-success" disabled>Bientôt disponible</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  standalone: false
})
export class DelivererDashboardComponent { }
