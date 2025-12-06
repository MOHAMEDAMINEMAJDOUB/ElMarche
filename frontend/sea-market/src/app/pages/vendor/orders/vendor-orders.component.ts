import { Component, OnInit, AfterViewInit, ChangeDetectorRef } from '@angular/core';
import { OrderService } from '../../../core/services/order.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({ selector: 'app-vendor-orders', templateUrl: './vendor-orders.component.html', standalone: false })
export class VendorOrdersComponent implements OnInit, AfterViewInit {
	orders: any[] = [];
	loading = false;
	constructor(
		private orderService: OrderService,
		private cdr: ChangeDetectorRef,
		private authService: AuthService
	) { }

	ngOnInit(): void {
		console.log('🚀 VendorOrdersComponent ngOnInit called');
		console.log('🔍 OrderService instance:', this.orderService);
		console.log('🔍 OrderService methods:', Object.getOwnPropertyNames(Object.getPrototypeOf(this.orderService)));

		// Load immediately on init
		this.loadPendingOrders();
	}

	ngAfterViewInit(): void {
		console.log('🎬 VendorOrdersComponent ngAfterViewInit called');

		// Backup loading with longer delay to ensure everything is ready
		setTimeout(() => {
			if (this.orders.length === 0 && !this.loading) {
				console.log('🔄 Backup loading triggered from ngAfterViewInit');
				this.loadPendingOrders();
			}
		}, 500);
	}	// Load all pending orders for vendor to review
	loadPendingOrders() {
		console.log('🔄 Loading pending orders...');
		console.log('🔄 Current loading state:', this.loading);
		console.log('🔄 Current orders count:', this.orders.length);

		this.loading = true;
		this.cdr.detectChanges(); // Force change detection

		this.orderService.getPendingOrders().subscribe({
			next: (res: any) => {
				console.log('✅ API Response received:', res);
				console.log('✅ Response type:', typeof res);
				console.log('✅ Is array:', Array.isArray(res));

				this.orders = Array.isArray(res) ? res : [];
				this.loading = false;

				console.log('📋 Orders assigned to component:', this.orders);
				console.log('📊 Final orders count:', this.orders.length);

				// Force change detection to update the view
				this.cdr.detectChanges();
			},
			error: (error) => {
				console.error('❌ Error loading pending orders:', error);
				console.error('❌ Error status:', error.status);
				console.error('❌ Error message:', error.message);
				console.error('❌ Full error object:', error);

				this.orders = [];
				this.loading = false;

				// Force change detection even on error
				this.cdr.detectChanges();

				// Show user-friendly error
				alert('Erreur lors du chargement des commandes en attente: ' + error.message);
			}
		});
	}

	// Legacy method - kept for compatibility
	load(vendorId: any) {
		this.orderService.getVendorOrders(vendorId).subscribe((res: any) => this.orders = res || []);
	}

	validate(order: any, accept: boolean) {
		const action = accept ? 'confirmer' : 'refuser';
		if (!confirm(`Voulez-vous ${action} la commande #${order.numCmd} ?`)) return;

		if (accept) {
			// Get the current vendor's ID from authentication
			const vendorId = this.authService.getUserId();

			if (!vendorId) {
				alert('Erreur: Vous devez être connecté en tant que vendeur pour confirmer une commande');
				return;
			}

			// Confirm the order using the authenticated vendor's ID
			this.orderService.confirmOrder(order.numCmd, vendorId, 'Confirmé depuis interface vendeur').subscribe({
				next: () => {
					alert('Commande confirmée avec succès!');
					this.loadPendingOrders(); // Reload the list
				},
				error: (error) => {
					console.error('Error confirming order:', error);
					alert('Erreur lors de la confirmation de la commande: ' + (error.error?.message || error.message));
				}
			});
		} else {
			// Cancel the order
			const reason = prompt('Raison de l\'annulation (optionnel):');
			if (reason === null) return; // User clicked cancel on prompt

			this.orderService.cancelOrder(order.numCmd, reason || 'Refusé par le vendeur').subscribe({
				next: () => {
					alert('Commande annulée avec succès!');
					this.loadPendingOrders(); // Reload the list
				},
				error: (error) => {
					console.error('Error cancelling order:', error);
					alert('Erreur lors de l\'annulation de la commande: ' + (error.error?.message || error.message));
				}
			});
		}
	}
}
