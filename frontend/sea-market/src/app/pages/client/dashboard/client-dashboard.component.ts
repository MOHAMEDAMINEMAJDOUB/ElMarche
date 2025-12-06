import { Component } from '@angular/core';

@Component({
  selector: 'app-client-dashboard',
  template: `
    <div class="container">
      <div class="row mb-4">
        <div class="col-12">
          <div class="card bg-primary text-white">
            <div class="card-body text-center py-5">
              <i class="fas fa-user-circle fa-4x mb-3"></i>
              <h2 class="fw-bold">Bienvenue dans votre espace client</h2>
              <p class="lead">Gérez vos commandes et découvrez nos produits de mer</p>
            </div>
          </div>
        </div>
      </div>

      <div class="row g-4">
        <div class="col-md-4">
          <div class="card h-100 border-0 shadow">
            <div class="card-body text-center p-4">
              <i class="fas fa-shopping-cart fa-3x text-primary mb-3"></i>
              <h5 class="card-title">Mes Commandes</h5>
              <p class="text-muted">Suivez l'état de vos commandes</p>
              <a routerLink="/client/orders" class="btn btn-primary">Voir mes commandes</a>
            </div>
          </div>
        </div>

        <div class="col-md-4">
          <div class="card h-100 border-0 shadow">
            <div class="card-body text-center p-4">
              <i class="fas fa-fish fa-3x text-success mb-3"></i>
              <h5 class="card-title">Produits</h5>
              <p class="text-muted">Découvrez nos produits frais</p>
              <a routerLink="/" class="btn btn-success">Voir les produits</a>
            </div>
          </div>
        </div>

        <div class="col-md-4">
          <div class="card h-100 border-0 shadow">
            <div class="card-body text-center p-4">
              <i class="fas fa-shopping-basket fa-3x text-warning mb-3"></i>
              <h5 class="card-title">Mon Panier</h5>
              <p class="text-muted">Articles en attente d'achat</p>
              <a routerLink="/client/cart" class="btn btn-warning">Voir le panier</a>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  standalone: false
})
export class ClientDashboardComponent { }
