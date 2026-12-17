import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { ClientsComponent } from './pages/clients/clients.component';
import { LoginComponent } from './pages/login/login.component';
import { RentalsComponent } from './pages/rentals/rentals.component';
import { ReportsComponent } from './pages/reports/reports.component';
import { VehiclesComponent } from './pages/vehicles/vehicles.component';

export const routes: Routes = [
  { 
    path: 'login', 
    component: LoginComponent 
  },
  { 
    path: 'rentals', 
    component: RentalsComponent, 
    canActivate: [authGuard] 
  },
  { 
    path: 'vehicles', 
    component: VehiclesComponent, 
    canActivate: [authGuard] 
  },
  { 
    path: 'clients', 
    component: ClientsComponent, 
    canActivate: [authGuard] 
  },
  { 
    path: 'reports', 
    component: ReportsComponent, 
    canActivate: [authGuard] 
  },
  { 
    path: '', 
    redirectTo: 'rentals', 
    pathMatch: 'full' 
  },
  { 
    path: '**', 
    redirectTo: 'rentals' 
  },
];
