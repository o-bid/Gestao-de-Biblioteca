import { Routes } from '@angular/router';
import { adminGuard, authGuard, guestGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/login/login.component').then((m) => m.LoginComponent)
  },
  {
    path: 'cadastro',
    canActivate: [guestGuard],
    loadComponent: () =>
      import('./features/cadastro/cadastro.component').then((m) => m.CadastroComponent)
  },
  { path: '', redirectTo: 'painel', pathMatch: 'full' },
  {
    path: 'painel',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/dashboard/dashboard.component').then((m) => m.DashboardComponent)
  },
  {
    path: 'livros',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/livros/livro-list.component').then((m) => m.LivroListComponent)
  },
  {
    path: 'livros/novo',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/livros/livro-form.component').then((m) => m.LivroFormComponent)
  },
  {
    path: 'livros/editar/:id',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/livros/livro-form.component').then((m) => m.LivroFormComponent)
  },
  {
    path: 'leitores',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/leitores/leitor-list.component').then((m) => m.LeitorListComponent)
  },
  {
    path: 'leitores/novo',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/leitores/leitor-form.component').then((m) => m.LeitorFormComponent)
  },
  {
    path: 'leitores/editar/:id',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/leitores/leitor-form.component').then((m) => m.LeitorFormComponent)
  },
  {
    path: 'emprestimos',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/emprestimos/emprestimo-list.component').then(
        (m) => m.EmprestimoListComponent
      )
  },
  {
    path: 'emprestimos/novo',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/emprestimos/emprestimo-form.component').then(
        (m) => m.EmprestimoFormComponent
      )
  },
  {
    path: 'multas',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/multas/multa-list.component').then((m) => m.MultaListComponent)
  },
  {
    path: 'usuarios',
    canActivate: [authGuard, adminGuard],
    loadComponent: () =>
      import('./features/usuarios/usuario-list.component').then((m) => m.UsuarioListComponent)
  },
  {
    path: 'usuarios/novo',
    canActivate: [authGuard, adminGuard],
    loadComponent: () =>
      import('./features/usuarios/usuario-form.component').then((m) => m.UsuarioFormComponent)
  },
  {
    path: 'usuarios/editar/:id',
    canActivate: [authGuard, adminGuard],
    loadComponent: () =>
      import('./features/usuarios/usuario-form.component').then((m) => m.UsuarioFormComponent)
  },
  { path: '**', redirectTo: 'painel' }
];
