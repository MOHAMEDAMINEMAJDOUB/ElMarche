import { Component, OnInit, OnDestroy, ChangeDetectorRef, NgZone } from '@angular/core';
import { ProductService } from '../../core/services/product.service';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject, Subject, combineLatest, timer, EMPTY } from 'rxjs';
import { map, startWith, catchError, debounceTime, distinctUntilChanged, takeUntil, tap, finalize, shareReplay, switchMap } from 'rxjs/operators';
import { AuthService, GuestUserInfo } from '../../core/services/auth.service';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  standalone: false,
  styles: [`
    .product-card {
      margin-bottom: 0.75rem;
      transition: transform 0.2s ease-in-out, box-shadow 0.2s ease-in-out;
    }
    .product-card:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 8px rgba(0,0,0,0.1);
    }
    .row.g-2 {
      --bs-gutter-x: 0.5rem;
      --bs-gutter-y: 0.5rem;
    }
    .loading-skeleton {
      background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
      background-size: 200% 100%;
      animation: loading 1.5s infinite;
    }
    @keyframes loading {
      0% { background-position: 200% 0; }
      100% { background-position: -200% 0; }
    }
    .error-card {
      border: 1px solid #dc3545;
      background-color: #f8d7da;
    }
  `]
})
export class HomeComponent implements OnInit, OnDestroy {
  // Simple state management
  private destroy$ = new Subject<void>();

  // Data
  products: any[] = [];
  loading = false;
  error: string | null = null;

  // Guest order form
  showGuestForm = false;
  pendingOrderProduct: any = null;
  pendingOrderType: 'direct' | 'cart' = 'direct';

  constructor(
    private productService: ProductService,
    private router: Router,
    private http: HttpClient,
    private authService: AuthService,
    private ngZone: NgZone
  ) { }

  ngOnInit(): void {
    console.log('🚀 HomeComponent ngOnInit - Loading products...');
    console.log('Initial state - loading:', this.loading, 'products:', this.products);
    this.loadProducts();
  }

  loadProducts(): void {
    this.loading = true;
    this.error = null;
    console.log('📡 Loading all available products from database...');
    console.log('🔗 API URL:', 'http://localhost:8080/api/produits/available-with-stock');

    // Load all available products (quantity > 0) from backend
    this.productService.getAvailableProducts()
      .subscribe({
        next: (response: any) => {
          this.ngZone.run(() => {
            console.log('✅ All available products loaded:', response);
            console.log('✅ Response type:', typeof response);
            console.log('✅ Is Array:', Array.isArray(response));

            if (Array.isArray(response)) {
              this.products = response;
              console.log('✅ Products set:', this.products);
            } else {
              console.warn('⚠️ Unexpected response format:', response);
              this.products = [];
            }

            // Set loading to false AFTER processing data
            this.loading = false;
            console.log('🏁 Loading finished, loading state set to false');

            console.log('📊 Final state:', {
              loading: this.loading,
              productsCount: this.products.length,
              products: this.products
            });
          });
        },
        error: (error) => {
          this.ngZone.run(() => {
            console.error('❌ Error loading available products:', error);
            console.error('❌ Error details:', {
              status: error.status,
              statusText: error.statusText,
              message: error.message,
              url: error.url
            });
            this.error = `Erreur lors du chargement des produits disponibles: ${error.status} ${error.statusText}`;
            this.products = [];

            // Set loading to false AFTER processing error
            this.loading = false;
            console.log('🏁 Loading finished (with error), loading state set to false');
          });
        }
      });
  } ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  // Simple refresh method
  refreshProducts(): void {
    console.log('🔄 Refreshing products...');
    this.loadProducts();
  }

  // Test API connectivity
  testApi(): void {
    console.log('🧪 Testing API connectivity...');
    fetch('http://localhost:8080/api/produits/available-with-stock')
      .then(response => {
        console.log('🧪 Fetch Response status:', response.status);
        console.log('🧪 Fetch Response headers:', response.headers);
        return response.json();
      })
      .then(data => {
        console.log('🧪 Fetch Success - Data received:', data);
        alert(`API Test Success: Received ${Array.isArray(data) ? data.length : '?'} products`);
      })
      .catch(error => {
        console.error('🧪 Fetch Error:', error);
        alert(`API Test Failed: ${error.message}`);
      });
  }

  // Retry method
  retryLoad(): void {
    this.loadProducts();
  }

  // Get image URL from database or fallback to default
  getProductImageUrl(product: any): string {
    const productType = product.type?.toLowerCase() || '';

    // 1. Check if espece has multimedia images
    if (product.espece && product.espece.multimedia && product.espece.multimedia.length > 0) {
      const especeImage = product.espece.multimedia[0];
      if (especeImage.url) {
        console.log('✅ Using espece multimedia image:', especeImage.url);
        return especeImage.url;
      }
    }

    // 2. Check if espece has direct imageUrl
    if (product.espece && product.espece.imageUrl) {
      console.log('✅ Using espece imageUrl:', product.espece.imageUrl);
      return product.espece.imageUrl;
    }

    // 3. Check if product has images from database
    if (product.images && product.images.length > 0) {
      const firstImage = product.images[0];
      if (firstImage.url) {
        console.log('✅ Using product database image:', firstImage.url);
        return firstImage.url;
      }
    }

    // 4. Check if product has direct imageUrl property
    if (product.imageUrl) {
      console.log('✅ Using product direct imageUrl:', product.imageUrl);
      return product.imageUrl;
    }

    // 5. Fallback to type-based default images
    const imageMap: { [key: string]: string } = {
      'thon': 'https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=400&h=300&fit=crop&auto=format&q=60',
      'crevette': 'https://images.unsplash.com/photo-1565680018434-b513d5e5fd47?w=400&h=300&fit=crop&auto=format&q=60',
      'sardine': 'https://images.unsplash.com/photo-1535339147830-d26bd89c6d7a?w=400&h=300&fit=crop&auto=format&q=60',
      'poisson': 'https://images.unsplash.com/photo-1544551763-77ef2d0cfc6c?w=400&h=300&fit=crop&auto=format&q=60',
      'crabe': 'https://images.unsplash.com/photo-1571091718767-18b5b1457add?w=400&h=300&fit=crop&auto=format&q=60',
      'homard': 'https://images.unsplash.com/photo-1571091655789-405eb7a3a3a8?w=400&h=300&fit=crop&auto=format&q=60'
    };

    const fallbackUrl = imageMap[productType] || imageMap['poisson'] || 'https://picsum.photos/400/300?random=' + (product.numPd || Math.random());
    console.log('⚠️ Using fallback image for', productType, ':', fallbackUrl);
    return fallbackUrl;
  }

  // Get image URL specifically for an espece (used in pack displays)
  getEspeceImageUrl(espece: any): string {
    if (!espece) {
      return this.getDefaultImageByType('poisson');
    }

    // 1. Check if espece has multimedia images
    if (espece.multimedia && espece.multimedia.length > 0) {
      const especeImage = espece.multimedia[0];
      if (especeImage.url) {
        console.log('✅ Using espece multimedia image:', especeImage.url);
        return especeImage.url;
      }
    }

    // 2. Check if espece has direct imageUrl
    if (espece.imageUrl) {
      console.log('✅ Using espece imageUrl:', espece.imageUrl);
      return espece.imageUrl;
    }

    // 3. Fallback based on espece designation or famille
    const especeType = (espece.designation || espece.famille || '').toLowerCase();
    return this.getDefaultImageByType(especeType);
  }

  // Helper method to get default images by type
  private getDefaultImageByType(type: string): string {
    const imageMap: { [key: string]: string } = {
      'thon': 'https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=400&h=300&fit=crop&auto=format&q=60',
      'dorade': 'https://images.unsplash.com/photo-1535339147830-d26bd89c6d7a?w=400&h=300&fit=crop&auto=format&q=60',
      'crevette': 'https://images.unsplash.com/photo-1565680018434-b513d5e5fd47?w=400&h=300&fit=crop&auto=format&q=60',
      'sardine': 'https://images.unsplash.com/photo-1535339147830-d26bd89c6d7a?w=400&h=300&fit=crop&auto=format&q=60',
      'poisson': 'https://images.unsplash.com/photo-1544551763-77ef2d0cfc6c?w=400&h=300&fit=crop&auto=format&q=60',
      'crabe': 'https://images.unsplash.com/photo-1571091718767-18b5b1457add?w=400&h=300&fit=crop&auto=format&q=60',
      'homard': 'https://images.unsplash.com/photo-1571091655789-405eb7a3a3a8?w=400&h=300&fit=crop&auto=format&q=60'
    };

    return imageMap[type] || imageMap['poisson'] || 'https://picsum.photos/400/300?random=' + Math.random();
  }

  // Check if product has image (either custom or default)
  hasProductImage(product: any): boolean {
    return true; // Always return true since we always have a default image
  }

  // Handle image loading error
  onImageError(event: any, product: any) {
    console.log('❌ Image failed to load for product:', product.type, event.target.src);
    event.target.style.display = 'none';
    const fallbackElement = document.getElementById('fallback-' + product.numPd);
    if (fallbackElement) {
      fallbackElement.style.display = 'flex';
    }
  }

  // Handle successful image load
  onImageLoad(event: any) {
    console.log('✅ Image loaded successfully:', event.target.src);
    event.target.style.display = 'block';
    // Hide fallback if it was showing
    const fallbackId = event.target.nextElementSibling?.id;
    if (fallbackId) {
      const fallbackElement = document.getElementById(fallbackId);
      if (fallbackElement) {
        fallbackElement.style.display = 'none';
      }
    }
  }



  addToCart(product: any) {
    console.log('🛒 Adding to cart:', product);

    // Get existing cart from localStorage
    const existingCart = JSON.parse(localStorage.getItem('cart') || '[]');

    // Check if product already exists in cart
    const existingItemIndex = existingCart.findIndex((item: any) =>
      item.product.numPd === product.numPd
    );

    if (existingItemIndex > -1) {
      // Update quantity if product already in cart
      existingCart[existingItemIndex].quantity += 1;
      console.log('📈 Updated quantity for existing item');
    } else {
      // Add new item to cart
      const cartItem = {
        product: product,
        quantity: 1
      };
      existingCart.push(cartItem);
      console.log('➕ Added new item to cart');
    }

    // Save updated cart
    localStorage.setItem('cart', JSON.stringify(existingCart));

    // Show success message
    alert(`${product.type || product.espece?.designation} ajouté au panier!\nVous pouvez continuer vos achats ou aller au panier pour finaliser.`);

    console.log('🛒 Cart updated:', existingCart);
  }

  orderDirectly(product: any) {
    console.log('💳 Creating direct order for:', product);

    // Check if user is logged in
    if (this.authService.isAuthenticated()) {
      // User is logged in - proceed normally
      this.proceedWithDirectOrder(product);
    } else {
      // User not logged in - show guest form
      this.pendingOrderProduct = product;
      this.pendingOrderType = 'direct';
      this.showGuestForm = true;
    }
  }

  private proceedWithDirectOrder(product: any, guestInfo?: GuestUserInfo) {
    // Ask user for quantity
    const quantityStr = prompt(`Combien de ${product.type || product.espece?.designation} voulez-vous commander?`, '1');

    if (!quantityStr || isNaN(Number(quantityStr)) || Number(quantityStr) <= 0) {
      alert('Quantité invalide');
      return;
    }

    const quantity = Number(quantityStr);

    // Prepare direct order data
    const directOrderData: any = {
      lieuLivraison: `Commande directe - ${product.type || product.espece?.designation}`,
      typeEmballage: 'Standard',
      cartItems: [{
        productId: product.numPd,
        quantity: quantity,
        prix: product.prix || 0
      }]
    };

    if (guestInfo) {
      // Guest user
      directOrderData.guestInfo = guestInfo;
      console.log('👤 Guest order - guestInfo:', guestInfo);
    } else {
      // Logged-in user - get real client ID from AuthService
      const clientId = this.getCurrentClientId();
      if (!clientId) {
        console.error('❌ No client ID found - user may not be properly authenticated');
        alert('Erreur: Impossible de récupérer votre identifiant client. Veuillez vous reconnecter.');
        return;
      }
      directOrderData.clientId = clientId;
      console.log('👤 Logged-in user - clientId:', clientId);
    }

    console.log('📦 Direct order data being sent:', JSON.stringify(directOrderData, null, 2));
    console.log('📦 Product details:', {
      numPd: product.numPd,
      type: product.type,
      prix: product.prix,
      stockQuantity: product.stockQuantity
    });

    // Import OrderService dynamically to avoid circular dependency
    import('../../core/services/order.service').then(({ OrderService }) => {
      // Create OrderService instance manually
      const orderService = new OrderService(this.http);

      orderService.createFromCart(directOrderData).subscribe({
        next: (response: any) => {
          console.log('✅ Direct order created successfully:', response);
          const userType = guestInfo ? 'invité' : 'client connecté';
          alert(`Commande ${userType} passée avec succès!\nNuméro de commande: ${response.numCmd}\nQuantité: ${quantity} x ${product.type || product.espece?.designation}`);
        },
        error: (error) => {
          console.error('❌ Error creating direct order:', error);
          console.error('❌ Error status:', error.status);
          console.error('❌ Error message:', error.message);
          console.error('❌ Error body:', error.error);

          // Show more detailed error message
          let errorMessage = 'Erreur lors de la création de la commande directe.';
          if (error.error && typeof error.error === 'string') {
            errorMessage += '\n' + error.error;
          } else if (error.message) {
            errorMessage += '\n' + error.message;
          }
          errorMessage += '\n\nVeuillez vérifier:\n- Que le produit est disponible en stock\n- Que vous êtes bien connecté\n- Puis réessayez.';

          alert(errorMessage);
        }
      });
    });
  }

  // Helper method to get current client ID from AuthService
  private getCurrentClientId(): number | null {
    const userId = this.authService.getUserId();
    if (userId) {
      console.log('✅ Retrieved client ID from AuthService:', userId);
      return userId;
    }

    // Fallback: check if there's a stored user in localStorage
    const storedUser = localStorage.getItem('currentUser');
    if (storedUser) {
      try {
        const user = JSON.parse(storedUser);
        if (user.id) {
          console.log('✅ Retrieved client ID from localStorage:', user.id);
          return user.id;
        }
      } catch (e) {
        console.error('❌ Error parsing stored user:', e);
      }
    }

    console.warn('⚠️ No client ID found - user may not be authenticated');
    return null;
  } viewProduct(product: any) {
    console.log('👁️ Viewing product:', product);
    this.router.navigate(['/product', product.numPd]);
  }

  // Get product unit from components
  getProductUnit(product: any): string {
    // Check if product has components with unit information
    if (product.espece && product.espece.components && product.espece.components.length > 0) {
      const component = product.espece.components[0];
      return component.unite || 'Pièce';
    }

    // Fallback: try to get from product type
    const productType = product.type?.toLowerCase() || '';
    if (productType.includes('thon') || productType.includes('sardine') || productType.includes('poisson')) {
      return 'Pièce';
    } else if (productType.includes('crevette') || productType.includes('crabe')) {
      return 'Kg';
    }

    return 'Pièce'; // Default fallback
  }

  // Guest form handlers
  onGuestFormSubmit(guestInfo: GuestUserInfo) {
    console.log('📝 Guest info submitted:', guestInfo);
    this.showGuestForm = false;

    if (this.pendingOrderType === 'direct' && this.pendingOrderProduct) {
      this.proceedWithDirectOrder(this.pendingOrderProduct, guestInfo);
    } else if (this.pendingOrderType === 'cart') {
      this.proceedWithCartOrder(guestInfo);
    }

    // Reset pending order
    this.pendingOrderProduct = null;
    this.pendingOrderType = 'direct';
  }

  onGuestFormCancel() {
    console.log('❌ Guest form cancelled');
    this.showGuestForm = false;
    this.pendingOrderProduct = null;
    this.pendingOrderType = 'direct';
  }

  private proceedWithCartOrder(guestInfo?: GuestUserInfo) {
    // Get cart from localStorage
    const cart = JSON.parse(localStorage.getItem('cart') || '[]');

    if (cart.length === 0) {
      alert('Votre panier est vide');
      return;
    }

    // Prepare cart order data
    const cartOrderData: any = {
      lieuLivraison: 'Commande panier',
      typeEmballage: 'Standard',
      cartItems: cart.map((item: any) => ({
        productId: item.product.numPd,
        quantity: item.quantity,
        prix: item.product.prix || 0
      }))
    };

    if (guestInfo) {
      // Guest user
      cartOrderData.guestInfo = guestInfo;
    } else {
      // Logged-in user
      cartOrderData.clientId = this.getCurrentClientId();
    }

    console.log('🛒 Cart order data being sent:', cartOrderData);

    // Import OrderService dynamically
    import('../../core/services/order.service').then(({ OrderService }) => {
      const orderService = new OrderService(this.http);

      orderService.createFromCart(cartOrderData).subscribe({
        next: (response: any) => {
          console.log('✅ Cart order created successfully:', response);
          const userType = guestInfo ? 'invité' : 'client connecté';
          alert(`Commande ${userType} passée avec succès!\nNuméro de commande: ${response.numCmd}\nNombre d'articles: ${cart.length}`);

          // Clear cart
          localStorage.removeItem('cart');
        },
        error: (error) => {
          console.error('❌ Error creating cart order:', error);
          alert('Erreur lors de la création de la commande. Veuillez réessayer.');
        }
      });
    });
  }

  // Authentication helpers
  isLoggedIn(): boolean {
    return this.authService.isAuthenticated();
  }

  getUserName(): string | null {
    return this.authService.getUserName();
  }

  // Quick login for testing
  quickLogin() {
    this.authService.quickLoginAsClient();
    alert('Connecté en tant que client test!');
  }

  quickLoginAsDeliverer() {
    this.authService.quickLoginAsDeliverer();
    alert('Connecté en tant que livreur test! Accédez à: /deliverer/orders');
    // Optionally redirect automatically
    this.router.navigate(['/deliverer/dashboard']);
  }

  logout() {
    this.authService.logout();
    alert('Déconnecté avec succès!');
  }

  // TrackBy function for performance
  trackByProductId(index: number, product: any): any {
    return product.numPd || index;
  }
}
