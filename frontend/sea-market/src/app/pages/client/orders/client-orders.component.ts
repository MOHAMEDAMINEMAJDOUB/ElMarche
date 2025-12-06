import { Component, OnInit, NgZone } from '@angular/core';
import { Router } from '@angular/router';
import { OrderService } from '../../../core/services/order.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-client-orders',
  templateUrl: './client-orders.component.html',
  standalone: false
})
export class ClientOrdersComponent implements OnInit {
  orders: any[] = [];
  loading = false;
  error: string | null = null;

  constructor(
    private orderService: OrderService,
    private authService: AuthService,
    private router: Router,
    private ngZone: NgZone
  ) { }

  ngOnInit(): void {
    this.loadOrders();
  }

  loadOrders(): void {
    const clientId = this.authService.getUserId();

    if (!clientId) {
      this.error = 'Vous devez être connecté pour voir vos commandes';
      return;
    }

    this.loading = true;
    this.error = null;

    this.orderService.getClientOrders(clientId).subscribe({
      next: (res: any) => {
        this.ngZone.run(() => {
          this.orders = res || [];
          this.loading = false;
          console.log('✅ Orders loaded:', this.orders);
        });
      },
      error: (err) => {
        this.ngZone.run(() => {
          this.error = 'Erreur lors du chargement des commandes';
          this.loading = false;
          console.error('❌ Error loading orders:', err);
        });
      }
    });
  }

  refreshOrders(): void {
    this.loadOrders();
  }

  confirmOrder(order: any): void {
    if (confirm(`Confirmer la commande #${order.numCmd} ?`)) {
      // For client confirmation, we might just update locally or call a specific endpoint
      alert('Commande confirmée ! Le vendeur va la préparer.');
      this.loadOrders();
    }
  }

  cancelOrder(order: any): void {
    const reason = prompt(`Annuler la commande #${order.numCmd} ?\nRaison (optionnel):`);

    if (reason !== null) { // User clicked OK (even if empty string)
      this.orderService.cancelOrder(order.numCmd, reason || 'Annulé par le client').subscribe({
        next: () => {
          alert('Commande annulée avec succès');
          this.loadOrders();
        },
        error: (err) => {
          console.error('Error cancelling order:', err);
          alert('Erreur lors de l\'annulation de la commande');
        }
      });
    }
  }

  viewOrderDetails(order: any): void {
    console.log('Order details:', order);
    alert(`Détails de la commande #${order.numCmd}\n\nStatut: ${this.getStatusLabel(order.etat)}\nTotal: ${this.calculateOrderTotal(order)} TND`);
  }

  getStatusLabel(status: string): string {
    const labels: { [key: string]: string } = {
      'EN_ATTENTE': 'En attente',
      'CONFIRMEE': 'Confirmée',
      'EN_LIVRAISON': 'En livraison',
      'LIVREE': 'Livrée',
      'ANNULEE': 'Annulée'
    };
    return labels[status] || status;
  }

  calculateOrderTotal(order: any): number {
    if (!order.lignesCommande || order.lignesCommande.length === 0) {
      return 0;
    }

    return order.lignesCommande.reduce((total: number, ligne: any) => {
      const prix = ligne.prixUnitaire || ligne.produit?.prix || 0;
      return total + (prix * ligne.qte);
    }, 0);
  }
}
