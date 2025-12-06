import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { NavbarComponent } from './shared/components/navbar/navbar.component';
import { LoginComponent } from './auth/login/login.component';
import { RegisterComponent } from './auth/register/register.component';
import { HomeComponent } from './pages/home/home.component';
import { ClientDashboardComponent } from './pages/client/dashboard/client-dashboard.component';
import { ClientCartComponent } from './pages/client/cart/client-cart.component';
import { ClientOrdersComponent } from './pages/client/orders/client-orders.component';
import { VendorDashboardComponent } from './pages/vendor/dashboard/vendor-dashboard.component';
import { VendorProductsComponent } from './pages/vendor/products/vendor-products.component';
import { VendorOrdersComponent } from './pages/vendor/orders/vendor-orders.component';
import { DelivererDashboardComponent } from './pages/deliverer/dashboard/deliverer-dashboard.component';
import { DelivererOrdersComponent } from './pages/deliverer/orders/deliverer-orders.component';
import { ProductDetailsComponent } from './pages/home/product-details/product-details.component';
import { HTTP_INTERCEPTORS } from '@angular/common/http';
import { AuthInterceptor } from './core/interceptors/auth.interceptor';

@NgModule({
  declarations: [
    AppComponent,
    NavbarComponent,
    LoginComponent,
    RegisterComponent,
    HomeComponent,
    ClientDashboardComponent,
    ClientCartComponent,
    ClientOrdersComponent,
    VendorDashboardComponent,
    VendorProductsComponent,
    VendorOrdersComponent,
    DelivererDashboardComponent,
    DelivererOrdersComponent,
    ProductDetailsComponent
  ],
  imports: [
    BrowserModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule,
    AppRoutingModule,
    RouterModule
  ],
  providers: [
    { provide: HTTP_INTERCEPTORS, useClass: AuthInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
