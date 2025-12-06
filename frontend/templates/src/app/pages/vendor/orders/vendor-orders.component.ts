import { Component, OnInit } from '@angular/core';
import { OrderService } from '../../../core/services/order.service';

@Component({ selector: 'app-vendor-orders', templateUrl: './vendor-orders.component.html' })
export class VendorOrdersComponent implements OnInit {
	orders: any[] = [];
	constructor(private orderService: OrderService) { }

	ngOnInit(): void { const vendorId = localStorage.getItem('userId'); if (vendorId) this.load(vendorId); }

	load(vendorId: any) { this.orderService.getVendorOrders(vendorId).subscribe((res: any) => this.orders = res || []); }

	validate(order: any, accept: boolean) {
		if (!confirm(accept ? 'Valider la commande ?' : 'Refuser la commande ?')) return;
		this.orderService.validateOrder(order.id, accept).subscribe(() => this.orders = this.orders.filter(o => o.id !== order.id));
	}
}
