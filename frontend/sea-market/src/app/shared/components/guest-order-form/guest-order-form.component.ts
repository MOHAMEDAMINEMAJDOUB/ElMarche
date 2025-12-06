import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { GuestUserInfo } from '../../../core/services/auth.service';

@Component({
  selector: 'app-guest-order-form',
  templateUrl: './guest-order-form.component.html',
  standalone: false,
  styleUrls: ['./guest-order-form.component.css']
})
export class GuestOrderFormComponent {
  @Input() product: any = null;
  @Input() cartItems: any[] = [];
  @Input() isVisible: boolean = false;
  @Output() onSubmit = new EventEmitter<GuestUserInfo>();
  @Output() onCancel = new EventEmitter<void>();

  guestForm: FormGroup;
  isSubmitting = false;

  constructor(private formBuilder: FormBuilder) {
    this.guestForm = this.formBuilder.group({
      nom: ['', [Validators.required, Validators.minLength(2)]],
      prenom: ['', [Validators.required, Validators.minLength(2)]],
      telephone: ['', [Validators.required, Validators.pattern(/^[0-9]{8,15}$/)]],
      adresse: ['', [Validators.required, Validators.minLength(10)]],
      email: ['', [Validators.email]] // Optional
    });
  }

  onSubmitForm() {
    if (this.guestForm.valid && !this.isSubmitting) {
      this.isSubmitting = true;
      const guestInfo: GuestUserInfo = this.guestForm.value;

      setTimeout(() => {
        this.onSubmit.emit(guestInfo);
        this.isSubmitting = false;
      }, 500);
    } else {
      // Mark all fields as touched to show validation errors
      Object.keys(this.guestForm.controls).forEach(key => {
        this.guestForm.get(key)?.markAsTouched();
      });
    }
  }

  onCancelForm() {
    this.guestForm.reset();
    this.onCancel.emit();
  }

  // Helper methods for template
  hasError(field: string, errorType: string): boolean {
    const control = this.guestForm.get(field);
    return !!(control && control.hasError(errorType) && (control.dirty || control.touched));
  }

  getErrorMessage(field: string): string {
    const control = this.guestForm.get(field);
    if (!control || !control.errors) return '';

    if (control.hasError('required')) {
      return `Le champ ${this.getFieldLabel(field)} est obligatoire`;
    }
    if (control.hasError('minlength')) {
      const minLength = control.getError('minlength').requiredLength;
      return `Le champ ${this.getFieldLabel(field)} doit contenir au moins ${minLength} caractères`;
    }
    if (control.hasError('pattern') && field === 'telephone') {
      return 'Le numéro de téléphone doit contenir entre 8 et 15 chiffres';
    }
    if (control.hasError('email')) {
      return 'L\'adresse email n\'est pas valide';
    }

    return '';
  }

  private getFieldLabel(field: string): string {
    const labels: { [key: string]: string } = {
      nom: 'Nom',
      prenom: 'Prénom',
      telephone: 'Téléphone',
      adresse: 'Adresse',
      email: 'Email'
    };
    return labels[field] || field;
  }

  getTotalPrice(): number {
    if (!this.cartItems || this.cartItems.length === 0) {
      return this.product?.prix || 0;
    }

    return this.cartItems.reduce((total, item) => {
      return total + ((item.product?.prix || 0) * (item.quantity || 1));
    }, 0);
  }
}
