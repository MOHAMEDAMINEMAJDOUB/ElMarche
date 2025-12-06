import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ProductService } from '../../../core/services/product.service';

@Component({ selector: 'app-product-details', templateUrl: './product-details.component.html', standalone: false })
export class ProductDetailsComponent implements OnInit {
  product: any = null;
  constructor(private route: ActivatedRoute, private productService: ProductService) { }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) this.productService.list().subscribe((res: any) => { this.product = (res || []).find((p: any) => String(p.id) === id); });
  }
}
