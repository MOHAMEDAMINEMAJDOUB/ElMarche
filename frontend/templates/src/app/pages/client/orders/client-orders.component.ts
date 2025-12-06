import { Component, OnInit } from '@angular/core';
import { OrderService } from '../../../core/services/order.service';

@Component({ selector: 'app-client-orders', templateUrl: './client-orders.component.html' })
export class ClientOrdersComponent implements OnInit {
  orders: any[] = [];
  constructor(private orderService: OrderService) { }

  ngOnInit(): void {
    const clientId = localStorage.getItem('userId');
    if (clientId) this.orderService.getClientOrders(clientId).subscribe((res: any) => this.orders = res || []);
  }
}
import { Component } from '@angular/core';
import { OrderService } from '../../../core/services/order.service';

@Component({ selector: 'app-client-orders', template: `<div class="container mt-4"><h3>Mes commandes</h3></div>` })
export class ClientOrdersComponent { constructor(private orderService: OrderService) { } }
