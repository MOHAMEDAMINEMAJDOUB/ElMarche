import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { ComponentService, StockComponent } from '../../../core/services/component.service';
import { ProduitService, Produit } from '../../../core/services/produit.service';
import { EspeceService, Espece } from '../../../core/services/espece.service';
import { AuthService } from '../../../core/services/auth.service';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Component({
  selector: 'app-vendor-stock',
  templateUrl: './vendor-stock.component.html',
  standalone: false
})
export class VendorStockComponent implements OnInit, OnDestroy {
  components: StockComponent[] = [];
  loading = false;
  error = '';
  success = '';

  // Product management properties
  produits: Produit[] = [];
  filteredProduits: Produit[] = [];
  categories: string[] = [];
  selectedCategory = '';
  produitsLoading = false;
  editingProduit: Produit | null = null;
  produitForm: Produit = { type: '', prix: 0 };

  // Especes data for categories
  especies: Espece[] = [];
  especesLoading = false;

  private destroy$ = new Subject<void>();

  constructor(
    private componentService: ComponentService,
    private produitService: ProduitService,
    private especeService: EspeceService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit() {
    this.loadComponents();
    this.loadProduits();
    this.loadEspeces();
  }

  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadComponents() {
    this.clearMessages();
    this.loading = true;

    this.componentService.getAllComponents()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => {
          this.components = Array.isArray(data) ? data : [];
          this.loading = false;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Error loading components:', err);
          this.error = 'Erreur lors du chargement des composants';
          this.components = [];
          this.loading = false;
          this.cdr.detectChanges();
        }
      });
  }  updateStock(component: StockComponent, change: number) {
    if (!component.idSerie) return;

    const newQuantity = (component.qte || 0) + change;
    if (newQuantity < 0) return;

    this.componentService.updateQuantity(component.idSerie, newQuantity).subscribe({
      next: (updated) => {
        const index = this.components.findIndex(c => c.idSerie === component.idSerie);
        if (index !== -1 && updated) {
          this.components[index] = updated;
          this.cdr.detectChanges();
        }
        this.success = `Stock ${change > 0 ? 'augmenté' : 'diminué'} avec succès`;
        setTimeout(() => this.success = '', 3000);
      },
      error: (err) => {
        console.error('Stock update error:', err);
        this.error = 'Erreur lors de la mise à jour du stock';
        setTimeout(() => this.error = '', 3000);
      }
    });
  }

  updateStockManual(component: StockComponent, newQuantity: number) {
    if (!component.idSerie || newQuantity < 0) return;

    this.componentService.updateQuantity(component.idSerie, newQuantity).subscribe({
      next: (updated) => {
        const index = this.components.findIndex(c => c.idSerie === component.idSerie);
        if (index !== -1 && updated) {
          this.components[index] = updated;
          this.cdr.detectChanges();
        }
        this.success = 'Stock mis à jour avec succès';
        setTimeout(() => this.success = '', 3000);
      },
      error: (err) => {
        console.error('Stock update error:', err);
        this.error = 'Erreur lors de la mise à jour du stock';
        setTimeout(() => this.error = '', 3000);
      }
    });
  }

  getStockStatus(qte: number): string {
    if (qte === 0) return 'danger';
    if (qte < 5) return 'warning';
    if (qte < 20) return 'info';
    return 'success';
  }

  getStockLabel(qte: number): string {
    if (qte === 0) return 'Rupture';
    if (qte < 5) return 'Critique';
    if (qte < 20) return 'Faible';
    return 'Disponible';
  }

  getAvailableCount(): number {
    return this.components.filter(c => (c.qte || 0) >= 20).length;
  }

  getLowStockCount(): number {
    return this.components.filter(c => (c.qte || 0) >= 5 && (c.qte || 0) < 20).length;
  }

  getCriticalStockCount(): number {
    return this.components.filter(c => (c.qte || 0) > 0 && (c.qte || 0) < 5).length;
  }

  getOutOfStockCount(): number {
    return this.components.filter(c => (c.qte || 0) === 0).length;
  }

  clearMessages() {
    this.error = '';
    this.success = '';
  }

  trackByComponent(index: number, component: StockComponent): number {
    return component.idSerie || index;
  }

  // Product Management Methods
  loadProduits() {
    this.produitsLoading = true;
    this.produitService.getAllProduits()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => {
          this.produits = Array.isArray(data) ? data : [];
          this.updateCategories();
          this.filterProduitsByCategory();
          this.produitsLoading = false;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Error loading produits:', err);
          this.error = 'Erreur lors du chargement des produits';
          this.produits = [];
          this.filteredProduits = [];
          this.produitsLoading = false;
          this.cdr.detectChanges();
        }
      });
  }

  loadEspeces() {
    this.especesLoading = true;
    this.especeService.getAllEspeces()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => {
          this.especies = Array.isArray(data) ? data : [];
          this.especesLoading = false;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Error loading especies:', err);
          this.especies = [];
          this.especesLoading = false;
          this.cdr.detectChanges();
        }
      });
  }

  updateCategories() {
    const uniqueTypes = [...new Set(this.produits.map(p => p.type).filter(Boolean))];
    this.categories = uniqueTypes.sort();
  }

  filterProduitsByCategory() {
    if (!this.selectedCategory) {
      this.filteredProduits = [...this.produits];
    } else {
      this.filteredProduits = this.produits.filter(p => p.type === this.selectedCategory);
    }
  }

  showAddProduitForm() {
    this.editingProduit = null;
    this.produitForm = { type: '', prix: 0 };
    this.clearMessages();
  }

  showEditProduitForm(produit: Produit) {
    this.editingProduit = produit;
    this.produitForm = { ...produit };
    this.clearMessages();
  }

  onProduitSubmit() {
    if (!this.produitForm.type.trim() || !this.produitForm.prix || this.produitForm.prix <= 0) {
      this.error = 'La catégorie/type et le prix sont obligatoires';
      return;
    }

    this.clearMessages();

    if (this.editingProduit) {
      // Update existing product
      this.produitService.updateProduit(this.editingProduit.numPd!, this.produitForm).subscribe({
        next: (updatedProduit) => {
          const index = this.produits.findIndex(p => p.numPd === updatedProduit.numPd);
          if (index !== -1) {
            this.produits[index] = updatedProduit;
          }
          this.updateCategories();
          this.filterProduitsByCategory();
          this.closeProduitModal();
          this.success = 'Produit mis à jour avec succès';
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Update produit error:', err);
          this.error = 'Erreur lors de la mise à jour du produit';
        }
      });
    } else {
      // Create new product
      const currentUserId = this.authService.getUserId();
      if (!currentUserId) {
        this.error = 'Utilisateur non authentifié';
        return;
      }

      this.produitService.createProduit(this.produitForm, currentUserId).subscribe({
        next: (newProduit) => {
          this.produits.push(newProduit);
          this.updateCategories();
          this.filterProduitsByCategory();
          this.closeProduitModal();
          this.success = 'Produit créé avec succès';
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Create produit error:', err);
          this.error = 'Erreur lors de la création du produit';
        }
      });
    }
  }

  deleteProduit(produit: Produit) {
    if (confirm(`Êtes-vous sûr de vouloir supprimer le produit "${produit.type}" ?`)) {
      this.produitService.deleteProduit(produit.numPd!).subscribe({
        next: () => {
          this.produits = this.produits.filter(p => p.numPd !== produit.numPd);
          this.updateCategories();
          this.filterProduitsByCategory();
          this.success = 'Produit supprimé avec succès';
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Delete produit error:', err);
          this.error = 'Erreur lors de la suppression du produit';
        }
      });
    }
  }

  closeProduitModal() {
    const modalElement = document.getElementById('produitModal');
    if (modalElement) {
      try {
        const modal = (window as any).bootstrap?.Modal?.getInstance(modalElement) ||
                     new (window as any).bootstrap.Modal(modalElement);
        modal.hide();
      } catch (error) {
        console.log('Bootstrap modal not available, using fallback');
        modalElement.style.display = 'none';
        modalElement.classList.remove('show');
        document.body.classList.remove('modal-open');
        const backdrop = document.querySelector('.modal-backdrop');
        if (backdrop) {
          backdrop.remove();
        }
      }
    }
  }

  getProduitEtatClass(etat: string): string {
    switch (etat.toLowerCase()) {
      case 'frais': return 'bg-success';
      case 'congelé': return 'bg-info';
      case 'conserve': return 'bg-warning';
      case 'séché': return 'bg-secondary';
      default: return 'bg-light text-dark';
    }
  }
}
