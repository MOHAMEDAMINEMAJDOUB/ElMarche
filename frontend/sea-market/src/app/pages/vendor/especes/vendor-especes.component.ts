import { Component, OnInit, OnDestroy, ChangeDetectorRef, AfterViewInit } from '@angular/core';
import { EspeceService, Espece } from '../../../core/services/espece.service';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Component({
  selector: 'app-vendor-especes',
  templateUrl: './vendor-especes.component.html',
  standalone: false
})
export class VendorEspecesComponent implements OnInit, OnDestroy, AfterViewInit {
  especes: Espece[] = [];
  showForm = false;
  editingEspece: Espece | null = null;
  form: Espece = { designation: '', famille: '', imageUrl: '', uniteDefaut: '' };
  error = '';
  success = '';
  loading = false;
  imageType = 'url'; // 'url' ou 'file'
  selectedFile: File | null = null;
  imagePreview: string | null = null;
  private destroy$ = new Subject<void>();

  constructor(
    private especeService: EspeceService,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit() {
    console.log('VendorEspecesComponent initialized');
    this.loadEspeces();
  }

  ngAfterViewInit() {
    // Load especes again after view is fully initialized
    // This helps with navigation issues
    setTimeout(() => {
      if (this.especes.length === 0) {
        console.log('View initialized, reloading especes...');
        this.loadEspeces();
      }
    }, 100);
  }

  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadEspeces() {
    console.log('Loading especes...');
    this.clearMessages();
    this.loading = true;

    this.especeService.getAllEspeces()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => {
          console.log('API Response received:', data);
          this.especes = Array.isArray(data) ? data : [];
          this.loading = false;
          console.log('Especes loaded, count:', this.especes.length);
          // Force change detection
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Error loading especes:', err);
          this.error = 'Erreur lors du chargement des espèces';
          this.especes = [];
          this.loading = false;
          this.cdr.detectChanges();
        }
      });
  }  showAddForm() {
    this.showForm = true;
    this.editingEspece = null;
    this.form = { designation: '', famille: '', imageUrl: '', uniteDefaut: '' };
    this.imageType = 'url';
    this.selectedFile = null;
    this.imagePreview = null;
    this.clearMessages();
  }

  showEditForm(espece: Espece) {
    this.showForm = true;
    this.editingEspece = espece;
    this.form = { ...espece };
    this.imageType = espece.imageUrl ? 'url' : 'file';
    this.selectedFile = null;
    this.imagePreview = null;
    this.clearMessages();
  }

  hideForm() {
    this.showForm = false;
    this.editingEspece = null;
    this.form = { designation: '', famille: '', imageUrl: '', uniteDefaut: '' };
    this.imageType = 'url';
    this.selectedFile = null;
    this.imagePreview = null;
    this.clearMessages();
  }

  closeModal() {
    // Close the Bootstrap modal
    const modalElement = document.getElementById('especeModal');
    if (modalElement) {
      try {
        const modal = (window as any).bootstrap?.Modal?.getInstance(modalElement) ||
                     new (window as any).bootstrap.Modal(modalElement);
        modal.hide();
      } catch (error) {
        console.log('Bootstrap modal not available, using fallback');
        // Fallback: hide modal manually
        modalElement.style.display = 'none';
        modalElement.classList.remove('show');
        document.body.classList.remove('modal-open');
        // Remove backdrop if exists
        const backdrop = document.querySelector('.modal-backdrop');
        if (backdrop) {
          backdrop.remove();
        }
      }
    }
    this.hideForm();
  }

  async onSubmit() {
    if (!this.form.designation.trim()) {
      this.error = 'La désignation est obligatoire';
      return;
    }

    // Validation selon le type d'image
    if (this.imageType === 'url') {
      if (!this.form.imageUrl || !this.form.imageUrl.trim()) {
        this.error = 'L\'URL de l\'image est obligatoire';
        return;
      }
      // Simple URL validation
      try {
        new URL(this.form.imageUrl);
      } catch {
        this.error = 'Veuillez entrer une URL d\'image valide';
        return;
      }
    } else if (this.imageType === 'file') {
      if (!this.selectedFile && !this.editingEspece) {
        this.error = 'Veuillez sélectionner un fichier image';
        return;
      }
    }

    this.clearMessages();

    // Si c'est un fichier, convertir en base64
    if (this.imageType === 'file' && this.selectedFile) {
      try {
        const base64Image = await this.convertFileToBase64(this.selectedFile);
        console.log('Taille de l\'image base64:', base64Image.length, 'caractères');
        this.form.imageUrl = base64Image;
      } catch (error) {
        console.error('Erreur conversion image:', error);
        this.error = 'Erreur lors du traitement de l\'image: ' + (error as Error).message;
        return;
      }
    }

    if (this.editingEspece) {
      this.especeService.updateEspece(this.editingEspece.idEspece!, this.form).subscribe({
        next: (updatedEspece) => {
          // Update the local array immediately
          if (updatedEspece) {
            const index = this.especes.findIndex(e => e.idEspece === updatedEspece.idEspece);
            if (index !== -1) {
              this.especes[index] = updatedEspece;
            }
          }
          this.closeModal(); // Close modal first
          this.success = 'Espèce mise à jour avec succès';
          // Also refresh from server to be sure
          this.loadEspeces();
        },
        error: (err) => {
          this.error = 'Erreur lors de la mise à jour';
          console.error('Update error:', err);
        }
      });
    } else {
      this.especeService.createEspece(this.form).subscribe({
        next: (newEspece) => {
          // Add the new espece to the local array immediately
          if (newEspece) {
            this.especes.push(newEspece);
          }
          this.closeModal(); // Close modal first
          this.success = 'Espèce créée avec succès';
          // Also refresh from server to be sure
          this.loadEspeces();
        },
        error: (err) => {
          this.error = 'Erreur lors de la création';
          console.error('Create error:', err);
        }
      });
    }
  }

  deleteEspece(espece: Espece) {
    if (confirm(`Êtes-vous sûr de vouloir supprimer l'espèce "${espece.designation}" ?`)) {
      this.especeService.deleteEspece(espece.idEspece!).subscribe({
        next: () => {
          // Remove from local array immediately
          this.especes = this.especes.filter(e => e.idEspece !== espece.idEspece);
          this.success = 'Espèce supprimée avec succès';
          // Also refresh from server to be sure
          this.loadEspeces();
        },
        error: (err) => this.error = 'Erreur lors de la suppression'
      });
    }
  }

  onFileSelected(event: any) {
    const file = event.target.files[0];
    if (file) {
      // Vérifier le type de fichier
      if (!file.type.startsWith('image/')) {
        this.error = 'Veuillez sélectionner un fichier image valide';
        return;
      }

      // Vérifier la taille (max 5MB)
      if (file.size > 5 * 1024 * 1024) {
        this.error = 'L\'image ne doit pas dépasser 5 MB';
        return;
      }

      this.selectedFile = file;

      // Créer un aperçu
      const reader = new FileReader();
      reader.onload = (e) => {
        this.imagePreview = e.target?.result as string;
      };
      reader.readAsDataURL(file);

      this.clearMessages();
    }
  }

  clearFileSelection() {
    this.selectedFile = null;
    this.imagePreview = null;
    // Reset file input
    const fileInput = document.querySelector('input[type="file"]') as HTMLInputElement;
    if (fileInput) {
      fileInput.value = '';
    }
  }

  // Redimensionner et convertir l'image en Base64
  private convertFileToBase64(file: File): Promise<string> {
    return new Promise((resolve, reject) => {
      const canvas = document.createElement('canvas');
      const ctx = canvas.getContext('2d');
      const img = new Image();

      img.onload = () => {
        // Calculer les nouvelles dimensions (max 800x600)
        const maxWidth = 800;
        const maxHeight = 600;
        let { width, height } = img;

        if (width > height) {
          if (width > maxWidth) {
            height = (height * maxWidth) / width;
            width = maxWidth;
          }
        } else {
          if (height > maxHeight) {
            width = (width * maxHeight) / height;
            height = maxHeight;
          }
        }

        canvas.width = width;
        canvas.height = height;

        // Dessiner l'image redimensionnée
        ctx?.drawImage(img, 0, 0, width, height);

        // Convertir en base64 avec compression
        const base64 = canvas.toDataURL('image/jpeg', 0.8);
        resolve(base64);
      };

      img.onerror = () => reject(new Error('Erreur lors du traitement de l\'image'));

      // Charger l'image
      const reader = new FileReader();
      reader.onload = (e) => {
        img.src = e.target?.result as string;
      };
      reader.onerror = () => reject(new Error('Erreur lors de la lecture du fichier'));
      reader.readAsDataURL(file);
    });
  }

  clearMessages() {
    this.error = '';
    this.success = '';
  }
}
