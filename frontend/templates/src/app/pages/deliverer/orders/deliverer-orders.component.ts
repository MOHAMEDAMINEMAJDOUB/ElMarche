import { Component, OnInit } from '@angular/core';
import { OrderService } from '../../../core/services/order.service';

@Component({ selector: 'app-deliverer-orders', templateUrl: './deliverer-orders.component.html' })
export class DelivererOrdersComponent implements OnInit {
	orders: any[] = [];
	constructor(private orderService: OrderService) { }

	ngOnInit(): void { this.load(); }

	load() { this.orderService.getValidatedOrders().subscribe((res: any) => this.orders = res || []); }

	accept(order: any) {
		// Backend: expected endpoint to accept/take an order. If none exists, this should be implemented server-side.
		this.orderService.validateOrder(order.id, true).subscribe(() => this.load());
	}

	markDelivered(order: any) {
		this.orderService.deliverOrder(order.id).subscribe(() => this.load());
	}
}
