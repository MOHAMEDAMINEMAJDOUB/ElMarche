import { Component, OnInit } from '@angular/core';
import { ProductService } from '../../../core/services/product.service';

@Component({ selector: 'app-vendor-products', templateUrl: './vendor-products.component.html' })
export class VendorProductsComponent implements OnInit {
	products: any[] = [];
	form: any = { name: '', description: '', price: 0 };
	editing: any = null;
	constructor(private productService: ProductService) { }

	ngOnInit(): void { this.load(); }

	load() { this.productService.list().subscribe((res: any) => this.products = res || []); }

	submit() {
		if (this.editing) {
			this.productService.update(this.editing.id, this.form).subscribe(() => { this.cancel(); this.load(); });
		} else {
			this.productService.create(this.form).subscribe(() => { this.form = { name: '', description: '', price: 0 }; this.load(); });
		}
	}

	edit(p: any) { this.editing = p; this.form = { ...p }; }

	delete(p: any) { if (confirm('Supprimer ce produit ?')) this.productService.delete(p.id).subscribe(() => this.load()); }

	cancel() { this.editing = null; this.form = { name: '', description: '', price: 0 }; }
}
