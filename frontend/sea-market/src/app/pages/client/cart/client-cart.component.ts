import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { OrderService } from '../../../core/services/order.service';
import { AuthService, GuestUserInfo } from '../../../core/services/auth.service';

interface CartItem {
  product: any;
  quantity: number;
}

@Component({
  selector: 'app-client-cart',
  templateUrl: './client-cart.component.html',
  standalone: false
})
export class ClientCartComponent implements OnInit {
  cartItems: CartItem[] = [];
  total = 0;

  // Guest checkout
  showGuestForm = false;

  constructor(
    private router: Router,
    private orderService: OrderService,
    private authService: AuthService
  ) { }

  ngOnInit() {
    this.loadCart();
    this.calculateTotal();
  }

  loadCart() {
    this.cartItems = JSON.parse(localStorage.getItem('cart') || '[]');
  }

  calculateTotal() {
    this.total = this.cartItems.reduce((sum, item) => {
      return sum + ((item.product.prix || 25) * item.quantity);
    }, 0);
  }

  updateQuantity(item: CartItem, newQuantity: number) {
    if (newQuantity <= 0) {
      this.removeItem(item);
      return;
    }
    item.quantity = newQuantity;
    this.saveCart();
    this.calculateTotal();
  }

  removeItem(item: CartItem) {
    const index = this.cartItems.findIndex(c => c.product.numPd === item.product.numPd);
    if (index > -1) {
      this.cartItems.splice(index, 1);
      this.saveCart();
      this.calculateTotal();
    }
  }

  clearCart() {
    this.cartItems = [];
    this.saveCart();
    this.calculateTotal();
  }

  saveCart() {
    localStorage.setItem('cart', JSON.stringify(this.cartItems));
  }

  checkout() {
    if (this.cartItems.length === 0) {
      alert('Votre panier est vide');
      return;
    }

    // Check if user is logged in
    if (this.authService.isAuthenticated()) {
      // User is logged in - proceed normally
      this.proceedWithCheckout();
    } else {
      // User not logged in - show guest form
      this.showGuestForm = true;
    }
  }

  private proceedWithCheckout(guestInfo?: GuestUserInfo) {
    // Convert cart items to the format expected by backend
    const cartItemsForBackend = this.cartItems.map(item => ({
      productId: item.product.numPd,
      quantity: item.quantity,
      prix: item.product.prix || 0
    }));

    // Prepare order data for backend with cart items
    const orderData: any = {
      lieuLivraison: `Commande panier - ${this.cartItems.length} articles`,
      typeEmballage: 'Standard',
      cartItems: cartItemsForBackend
    };

    if (guestInfo) {
      // Guest user
      orderData.guestInfo = guestInfo;
    } else {
      // Logged-in user
      orderData.clientId = this.getCurrentClientId();
    }

    console.log('🛒 Checkout - Order data being sent:', orderData);

    // Call the order service to create the order
    this.orderService.createFromCart(orderData).subscribe({
      next: (response: any) => {
        console.log('✅ Order created successfully:', response);
        const userType = guestInfo ? 'invité' : 'client connecté';
        alert(`Commande ${userType} passée avec succès!\nNuméro de commande: ${response.numCmd}\nNombre d'articles: ${this.cartItems.length}`);
        this.clearCart();

        // Redirect based on user type
        if (guestInfo) {
          this.router.navigate(['/']);
        } else {
          this.router.navigate(['/client/orders']);
        }
      },
      error: (error) => {
        console.error('❌ Error creating order:', error);
        console.error('❌ Error details:', {
          status: error.status,
          statusText: error.statusText,
          message: error.message,
          url: error.url,
          body: error.error
        });

        let errorMessage = 'Erreur lors de la création de la commande.';
        if (error.error && typeof error.error === 'string') {
          errorMessage += ` ${error.error}`;
        } else if (error.status === 404) {
          errorMessage += ' Endpoint non trouvé.';
        } else if (error.status === 400) {
          errorMessage += ' Données invalides.';
        }

        alert(errorMessage + ' Veuillez réessayer.');
      }
    });
  }

  // Guest form handlers
  onGuestFormSubmit(guestInfo: GuestUserInfo) {
    console.log('📝 Guest checkout info submitted:', guestInfo);
    this.showGuestForm = false;
    this.proceedWithCheckout(guestInfo);
  }

  onGuestFormCancel() {
    console.log('❌ Guest checkout cancelled');
    this.showGuestForm = false;
  }

  // Authentication helpers
  isLoggedIn(): boolean {
    return this.authService.isAuthenticated();
  }

  getUserName(): string | null {
    return this.authService.getUserName();
  }

  // Helper method to get current client ID
  private getCurrentClientId(): number {
    const userId = this.authService.getUserId();
    return userId || 2; // Fallback to test client
  }

  continueShopping() {
    this.router.navigate(['/']);
  }
}
