import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'livros', pathMatch: 'full' },
  {
    path: 'livros',
    loadComponent: () =>
      import('./features/livros/livro-list.component').then((m) => m.LivroListComponent)
  },
  {
    path: 'livros/novo',
    loadComponent: () =>
      import('./features/livros/livro-form.component').then((m) => m.LivroFormComponent)
  },
  {
    path: 'livros/editar/:id',
    loadComponent: () =>
      import('./features/livros/livro-form.component').then((m) => m.LivroFormComponent)
  },
  { path: '**', redirectTo: 'livros' }
];
