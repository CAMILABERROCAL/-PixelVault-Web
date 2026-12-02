import { Routes } from '@angular/router';
import { adminGuard } from './core/guards';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    title: 'PixelVault | Catálogo',
    loadComponent: () => import('./pages/catalogo/catalogo').then((m) => m.Catalogo),
  },
  {
    path: 'mis-compras',
    title: 'PixelVault | Mis compras',
    loadComponent: () => import('./pages/mis-compras/mis-compras').then((m) => m.MisCompras),
  },
  {
    path: 'login',
    title: 'PixelVault | Iniciar sesión',
    loadComponent: () => import('./pages/login/login').then((m) => m.Login),
  },
  {
    path: 'registro',
    title: 'PixelVault | Registro',
    loadComponent: () => import('./pages/registro/registro').then((m) => m.Registro),
  },
  {
    path: 'admin',
    canActivate: [adminGuard],
    title: 'PixelVault | Administración',
    loadComponent: () => import('./pages/admin-panel/admin-panel').then((m) => m.AdminPanel),
  },
  {
    path: 'admin/videojuegos/nuevo',
    canActivate: [adminGuard],
    title: 'PixelVault | Nuevo videojuego',
    loadComponent: () => import('./pages/admin-form/admin-form').then((m) => m.AdminForm),
  },
    {
    path: 'admin/videojuegos/:id/editar',
    canActivate: [adminGuard],
    title: 'PixelVault | Editar videojuego',
    loadComponent: () => import('./pages/admin-form/admin-form').then((m) => m.AdminForm),
  },
  {
    path: 'admin/ventas',
    canActivate: [adminGuard],
    title: 'PixelVault | Ventas',
    loadComponent: () => import('./pages/admin-ventas/admin-ventas').then((m) => m.AdminVentas),
  },
  {
    path: '**',
    title: 'PixelVault | No encontrado',
    loadComponent: () => import('./pages/no-encontrado/no-encontrado').then((m) => m.NoEncontrado),
  },
];
