import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth-guard';
import { rolGuard } from './core/guards/rol-guard';

export const routes: Routes = [
  {
    path: 'auth/callback',
    loadComponent: () => import('./core/auth/auth-callback').then((m) => m.AuthCallback),
  },
  {
    path: '',
    loadComponent: () => import('./core/layout/layout').then((m) => m.Layout),
    children: [
      // Público
      {
        path: '',
        loadComponent: () => import('./core/inicio/inicio').then((m) => m.Inicio),
      },
      {
        path: 'propiedad/:id',
        loadComponent: () =>
          import('./features/propiedad/propiedad-detalle').then((m) => m.PropiedadDetalle),
      },

      // Cualquier usuario con sesión
      {
        path: 'panel',
        canActivate: [authGuard],
        loadComponent: () => import('./features/panel/panel').then((m) => m.Panel),
      },

      // VENDEDOR y ADMIN: gestión de propiedades
      {
        path: 'mis-propiedades',
        canActivate: [authGuard, rolGuard('VENDEDOR', 'ADMIN')],
        loadComponent: () => import('./features/propiedad/propiedad-list').then((m) => m.PropiedadList),
      },
      {
        path: 'mis-propiedades/nueva',
        canActivate: [authGuard, rolGuard('VENDEDOR', 'ADMIN')],
        loadComponent: () => import('./features/propiedad/propiedad-form').then((m) => m.PropiedadForm),
      },
      {
        path: 'mis-propiedades/:id/editar',
        canActivate: [authGuard, rolGuard('VENDEDOR', 'ADMIN')],
        loadComponent: () => import('./features/propiedad/propiedad-form').then((m) => m.PropiedadForm),
      },

      // ADMIN: tipos de propiedad y pagos
      {
        path: 'tipos-propiedad',
        canActivate: [authGuard, rolGuard('ADMIN')],
        loadComponent: () =>
          import('./features/propiedad/tipoPropiedad-list').then((m) => m.TipoPropiedadList),
      },
      {
        path: 'tipos-propiedad/nueva',
        canActivate: [authGuard, rolGuard('ADMIN')],
        loadComponent: () =>
          import('./features/propiedad/tipoPropiedad-form').then((m) => m.TipoPropiedadForm),
      },
      {
        path: 'tipos-propiedad/:id/editar',
        canActivate: [authGuard, rolGuard('ADMIN')],
        loadComponent: () =>
          import('./features/propiedad/tipoPropiedad-form').then((m) => m.TipoPropiedadForm),
      },
      {
        path: 'pagos',
        canActivate: [authGuard, rolGuard('ADMIN')],
        loadComponent: () => import('./features/reservas/pago-list').then((m) => m.PagoList),
      },

      // CLIENTE: visitas; VENDEDOR: agenda de visitas a sus propiedades
      {
        path: 'visitas/nueva',
        canActivate: [authGuard, rolGuard('CLIENTE')],
        loadComponent: () => import('./features/visitas/visita-crear').then((m) => m.VisitaCrear),
      },
      {
        path: 'mis-visitas',
        canActivate: [authGuard, rolGuard('CLIENTE')],
        loadComponent: () => import('./features/visitas/mis-visitas').then((m) => m.MisVisitas),
      },
      {
        path: 'agenda',
        canActivate: [authGuard, rolGuard('VENDEDOR')],
        loadComponent: () => import('./features/visitas/visita-agenda').then((m) => m.VisitaAgendaPage),
      },

      // CLIENTE: perfil y reservas
      {
        path: 'mi-perfil',
        canActivate: [authGuard, rolGuard('CLIENTE')],
        loadComponent: () => import('./features/clientes/perfil').then((m) => m.Perfil),
      },
      {
        path: 'reservas/nueva',
        canActivate: [authGuard, rolGuard('CLIENTE')],
        loadComponent: () => import('./features/reservas/reserva-crear').then((m) => m.ReservaCrear),
      },
      {
        path: 'mis-pedidos',
        canActivate: [authGuard, rolGuard('CLIENTE')],
        loadComponent: () => import('./features/reservas/mis-pedidos').then((m) => m.MisPedidos),
      },
    ],
  },
];
