import { Component, OnInit, AfterViewInit, ChangeDetectorRef } from '@angular/core';
import { ProductService } from '../../../core/services/product.service';
import { EspeceService, Espece } from '../../../core/services/espece.service';

@Component({ selector: 'app-vendor-products', templateUrl: './vendor-products.component.html', standalone: false })
export class VendorProductsComponent implements OnInit, AfterViewInit {
	products: any[] = [];
	form: any = {
		type: 'simple',  // 'simple' or 'pack'
		name: '',
		description: '',
		price: 0,
		stockQuantity: 1,
		selectedEspeces: [],
		packComponents: []  // Array to store espece + quantity for packs
	};
	editing: any = null;
	loading = false;
	especies: Espece[] = [];

	constructor(
		private productService: ProductService,
		private especeService: EspeceService,
		private cdr: ChangeDetectorRef
	) { }

	ngOnInit(): void {
		console.log('🚀 VendorProductsComponent ngOnInit called');
		console.log('🔍 ProductService instance:', this.productService);

		// Load immediately on init
		this.load();
		this.loadEspeces();
	}

	ngAfterViewInit(): void {
		console.log('🎬 VendorProductsComponent ngAfterViewInit called');

		// Backup loading with delay to ensure everything is ready
		setTimeout(() => {
			if (this.products.length === 0 && !this.loading) {
				console.log('🔄 Backup loading triggered from ngAfterViewInit');
				this.load();
			}
		}, 500);
	}

	load() {
		console.log('🔄 Loading vendor products...');
		console.log('🔄 Current loading state:', this.loading);
		console.log('🔄 Current products count:', this.products.length);

		this.loading = true;
		this.cdr.detectChanges(); // Force change detection

		// Charger les produits simples et les packs
		this.productService.list().subscribe({
			next: (simpleProducts: any) => {
				console.log('✅ Simple Products loaded:', simpleProducts);

				// Charger aussi les packs avec détails
				this.productService.getAvailablePacksWithDetails().subscribe({
					next: (packs: any) => {
						console.log('✅ Packs loaded:', packs);

						// Combiner les produits simples et les packs
						const allProducts = [];

						// Ajouter les produits simples
						if (Array.isArray(simpleProducts)) {
							allProducts.push(...simpleProducts.map((p: any) => ({ ...p, isPack: false })));
						}

						// Ajouter les packs
						if (Array.isArray(packs)) {
							allProducts.push(...packs.map((p: any) => ({ ...p, isPack: true })));
						}

						this.products = allProducts;
						this.loading = false;

						console.log('📋 All vendor products assigned:', this.products);
						console.log('📊 Final vendor products count:', this.products.length);

						// Force change detection to update the view
						this.cdr.detectChanges();
					},
					error: (error) => {
						console.warn('⚠️ Error loading packs, showing only simple products:', error);
						// En cas d'erreur avec les packs, afficher seulement les produits simples
						this.products = Array.isArray(simpleProducts) ? simpleProducts.map((p: any) => ({ ...p, isPack: false })) : [];
						this.loading = false;
						this.cdr.detectChanges();
					}
				});
			},
			error: (error) => {
				console.error('❌ Error loading vendor products:', error);
				console.error('❌ Error status:', error.status);
				console.error('❌ Error message:', error.message);

				this.products = [];
				this.loading = false;

				// Force change detection even on error
				this.cdr.detectChanges();
			}
		});
	}

	loadEspeces() {
		this.especeService.getAllEspeces().subscribe({
			next: (especies) => {
				this.especies = especies;
				console.log('✅ Especies loaded:', especies);
			},
			error: (error) => {
				console.error('❌ Error loading especies:', error);
			}
		});
	}

	submit() {
		if (this.form.type === 'pack') {
			// Validation pour les packs
			if (!this.form.packComponents || this.form.packComponents.length === 0) {
				alert('Un pack doit contenir au minimum 1 espèce');
				return;
			}

			// Créer un pack
			const packData = {
				type: this.form.name,
				prix: this.form.price,
				description: this.form.description,
				stockQuantity: this.form.stockQuantity,
				components: this.form.packComponents.map((component: any) => ({
					especeId: component.espece.idEspece,
					quantity: component.quantity,
					unite: component.espece.uniteDefaut || 'pièce'
				})),
				agentId: this.getCurrentAgentId() // À implémenter selon votre système d'auth
			};

			this.productService.createPack(packData).subscribe({
				next: () => {
					console.log('✅ Pack created successfully');
					this.resetForm();
					this.load();
				},
				error: (error) => {
					console.error('❌ Error creating pack:', error);
					alert('Erreur lors de la création du pack');
				}
			});
		} else {
			// Création de produit simple (logique existante)
			if (this.editing) {
				this.productService.update(this.editing.id, this.form).subscribe(() => {
					this.cancel();
					this.load();
				});
			} else {
				this.productService.create(this.form).subscribe(() => {
					this.resetForm();
					this.load();
				});
			}
		}
	}

	getCurrentAgentId(): number | null {
		// TODO: Implémenter selon votre système d'authentification
		// Pour l'instant, retourner null (sera géré côté backend)
		return null;
	}

	onProductTypeChange() {
		// Réinitialiser la sélection des espèces quand on change de type
		if (this.form.type === 'simple') {
			this.form.selectedEspeces = [];
			this.form.packComponents = [];
		}
	}

	toggleEspeceSelection(espece: Espece) {
		const index = this.form.selectedEspeces.findIndex((e: Espece) => e.idEspece === espece.idEspece);
		if (index > -1) {
			this.form.selectedEspeces.splice(index, 1);
		} else {
			this.form.selectedEspeces.push(espece);
		}
	}

	isEspeceSelected(espece: Espece): boolean {
		return this.form.selectedEspeces.some((e: Espece) => e.idEspece === espece.idEspece);
	}

	addEspeceToPack(espece: Espece) {
		const existingComponent = this.form.packComponents.find((c: any) => c.espece.idEspece === espece.idEspece);
		if (!existingComponent) {
			this.form.packComponents.push({
				espece: espece,
				quantity: 1
			});
		}
	}

	removeEspeceFromPack(espece: Espece) {
		const index = this.form.packComponents.findIndex((c: any) => c.espece.idEspece === espece.idEspece);
		if (index > -1) {
			this.form.packComponents.splice(index, 1);
		}
	}

	isEspeceInPack(espece: Espece): boolean {
		return this.form.packComponents.some((c: any) => c.espece.idEspece === espece.idEspece);
	}

	updateQuantity(espece: Espece, quantity: number) {
		const component = this.form.packComponents.find((c: any) => c.espece.idEspece === espece.idEspece);
		if (component) {
			component.quantity = Math.max(1, quantity); // Minimum 1
		}
	}

	getEspeceQuantity(espece: Espece): number {
		const component = this.form.packComponents.find((c: any) => c.espece.idEspece === espece.idEspece);
		return component ? component.quantity : 1;
	}

	edit(p: any) {
		this.editing = p;
		this.form = { ...p };
		// TODO: Charger les espèces du pack si c'est un pack
	}

	delete(p: any) {
		if (confirm('Supprimer ce produit ?')) {
			this.productService.delete(p.numPd).subscribe(() => this.load());
		}
	}

	cancel() {
		this.editing = null;
		this.resetForm();
	}

	resetForm() {
		this.form = {
			type: 'simple',
			name: '',
			description: '',
			price: 0,
			stockQuantity: 1,
			selectedEspeces: [],
			packComponents: []
		};
	}
}
