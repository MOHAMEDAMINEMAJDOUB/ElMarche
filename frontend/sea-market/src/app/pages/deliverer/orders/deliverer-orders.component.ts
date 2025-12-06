import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { OrderService } from '../../../core/services/order.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({ selector: 'app-deliverer-orders', templateUrl: './deliverer-orders.component.html', standalone: false })
export class DelivererOrdersComponent implements OnInit {
	orders: any[] = [];
	loading = false;

	constructor(
		private orderService: OrderService,
		private authService: AuthService,
		private cdr: ChangeDetectorRef
	) { }

	ngOnInit(): void {
		this.loadReadyOrders();
	}

	loadReadyOrders() {
		this.loading = true;
		console.log('🚚 Loading orders ready for delivery...');
		console.log('🔗 API URL being called:', 'http://localhost:8080/api/commandes/ready-for-delivery');

		this.orderService.getValidatedOrders().subscribe({
			next: (res: any) => {
				console.log('✅ Orders loaded successfully:');
				console.log('📊 Response type:', typeof res);
				console.log('📊 Response length:', res?.length || 0);
				console.log('📋 Full response:', res);

				const allOrders = res || [];
				const currentDelivererId = this.authService.getUserId();

				// Filter orders to show:
				// 1. Orders with status "en_cours" (available for all deliverers)
				// 2. Orders with status "en_charge" assigned to current deliverer
				this.orders = allOrders.filter((order: any) => {
					if (order.etatCmd === 'en_cours') {
						return true; // Show all "en_cours" orders
					}
					if (order.etatCmd === 'en_charge' && order.livreur && order.livreur.id === currentDelivererId) {
						return true; // Show "en_charge" orders only if assigned to me
					}
					return false;
				});

				this.loading = false;

				if (this.orders.length === 0) {
					console.warn('⚠️ No orders found for this deliverer');
				} else {
					console.log('🎯 Orders array populated with', this.orders.length, 'items');
				}

				// Force Angular to detect changes
				this.cdr.detectChanges();
			},
			error: (error) => {
				console.error('❌ Error loading orders:');
				console.error('🔍 Error details:', error);
				console.error('🔍 Error status:', error.status);
				console.error('🔍 Error message:', error.message);
				console.error('🔍 Full error object:', error);

				this.orders = [];
				this.loading = false;
			}
		});
	}

	assignToMe(order: any) {
		if (!confirm(`Prendre en charge la commande #${order.numCmd} ?`)) return;

		const delivererId = this.authService.getUserId();

		if (!delivererId) {
			alert('Erreur: Vous devez être connecté en tant que livreur');
			return;
		}

		console.log('🎯 Assigning order', order.numCmd, 'to deliverer', delivererId);

		this.orderService.assignDeliverer(order.numCmd, delivererId).subscribe({
			next: () => {
				alert('Commande prise en charge avec succès!');
				this.loadReadyOrders(); // Reload to remove this order from the list
			},
			error: (error) => {
				console.error('❌ Error assigning order:', error);
				alert('Erreur lors de la prise en charge: ' + (error.error?.message || error.message));
			}
		});
	}

	unassignFromMe(order: any) {
		if (!confirm(`Annuler la prise en charge de la commande #${order.numCmd} ?`)) return;

		console.log('🔄 Unassigning order', order.numCmd);

		this.orderService.unassignDeliverer(order.numCmd).subscribe({
			next: () => {
				alert('Prise en charge annulée avec succès!');
				this.loadReadyOrders(); // Reload to update the list
			},
			error: (error) => {
				console.error('❌ Error unassigning order:', error);
				alert('Erreur lors de l\'annulation: ' + (error.error?.message || error.message));
			}
		});
	}

	isAssignedToMe(order: any): boolean {
		const currentDelivererId = this.authService.getUserId();
		return order.livreur != null && order.livreur.id === currentDelivererId;
	}

	markDelivered(order: any) {
		if (!confirm(`Marquer la commande #${order.numCmd} comme livrée ?`)) return;

		console.log('📦 Marking order as delivered:', order.numCmd);
		this.orderService.deliverOrder(order.numCmd).subscribe({
			next: () => {
				alert('Commande marquée comme livrée!');
				this.loadReadyOrders();
			},
			error: (error) => {
				console.error('❌ Error marking as delivered:', error);
				alert('Erreur lors de la livraison');
			}
		});
	}
}
