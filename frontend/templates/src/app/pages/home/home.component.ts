import { Component, OnInit } from '@angular/core';
import { ProductService } from '../../core/services/product.service';
import { Router } from '@angular/router';

@Component({ selector: 'app-home', templateUrl: './home.component.html' })
export class HomeComponent implements OnInit {
  products: any[] = [];
  constructor(private productService: ProductService, private router: Router) { }

  ngOnInit(): void {
    this.load();
  }

  load() { this.productService.list().subscribe((res: any) => this.products = res || []); }

  addToCart(product: any) {
    const cart = JSON.parse(localStorage.getItem('cart') || '[]');
    const found = cart.find((c: any) => c.product.id === product.id);
    if (found) found.quantity++;
    else cart.push({ product, quantity: 1 });
    localStorage.setItem('cart', JSON.stringify(cart));
    alert('Ajouté au panier');
  }

  viewProduct(product: any) {
    this.router.navigate(['/product', product.id]);
  }
}
