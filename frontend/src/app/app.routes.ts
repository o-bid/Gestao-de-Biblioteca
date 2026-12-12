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
  {
    path: 'leitores',
    loadComponent: () =>
      import('./features/leitores/leitor-list.component').then((m) => m.LeitorListComponent)
  },
  {
    path: 'leitores/novo',
    loadComponent: () =>
      import('./features/leitores/leitor-form.component').then((m) => m.LeitorFormComponent)
  },
  {
    path: 'leitores/editar/:id',
    loadComponent: () =>
      import('./features/leitores/leitor-form.component').then((m) => m.LeitorFormComponent)
  },
  {
    path: 'emprestimos',
    loadComponent: () =>
      import('./features/emprestimos/emprestimo-list.component').then(
        (m) => m.EmprestimoListComponent
      )
  },
  {
    path: 'emprestimos/novo',
    loadComponent: () =>
      import('./features/emprestimos/emprestimo-form.component').then(
        (m) => m.EmprestimoFormComponent
      )
  },
  { path: '**', redirectTo: 'livros' }
];
