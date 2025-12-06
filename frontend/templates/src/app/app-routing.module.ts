import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './auth/login/login.component';
import { RegisterComponent } from './auth/register/register.component';
import { HomeComponent } from './pages/home/home.component';
import { AuthGuard } from './core/guards/auth.guard';
import { RoleGuard } from './core/guards/role.guard';

// Client pages
import { ClientDashboardComponent } from './pages/client/dashboard/client-dashboard.component';
import { ClientOrdersComponent } from './pages/client/orders/client-orders.component';
import { ClientCartComponent } from './pages/client/cart/client-cart.component';

// Vendor pages
import { VendorDashboardComponent } from './pages/vendor/dashboard/vendor-dashboard.component';
import { VendorProductsComponent } from './pages/vendor/products/vendor-products.component';
import { VendorOrdersComponent } from './pages/vendor/orders/vendor-orders.component';

// Deliverer pages
import { DelivererDashboardComponent } from './pages/deliverer/dashboard/deliverer-dashboard.component';
import { DelivererOrdersComponent } from './pages/deliverer/orders/deliverer-orders.component';

const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  { path: 'client', canActivate: [AuthGuard, RoleGuard], data: { role: 'CLIENT' }, children: [
    { path: 'dashboard', component: ClientDashboardComponent },
    { path: 'orders', component: ClientOrdersComponent },
    { path: 'cart', component: ClientCartComponent }
  ]},

  { path: 'vendor', canActivate: [AuthGuard, RoleGuard], data: { role: 'VENDOR' }, children: [
    { path: 'dashboard', component: VendorDashboardComponent },
    { path: 'products', component: VendorProductsComponent },
    { path: 'orders', component: VendorOrdersComponent }
  ]},

  { path: 'deliverer', canActivate: [AuthGuard, RoleGuard], data: { role: 'DELIVERER' }, children: [
    { path: 'dashboard', component: DelivererDashboardComponent },
    { path: 'orders', component: DelivererOrdersComponent }
  ]},

  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
