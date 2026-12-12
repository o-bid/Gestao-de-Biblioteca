import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Livro } from './livro.model';
import { LivroService } from './livro.service';
import { mensagemErro } from '../../shared/mensagem-erro';

@Component({
  selector: 'app-livro-list',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './livro-list.component.html',
  styleUrl: './livro-list.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class LivroListComponent {
  private readonly service = inject(LivroService);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  readonly livros = signal<Livro[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly page = signal(0);
  readonly size = 20;
  readonly totalPages = signal(0);
  readonly totalElements = signal(0);
  readonly removingId = signal<number | null>(null);

  readonly filtros = this.fb.nonNullable.group({
    q: '',
    categoria: ''
  });

  constructor() {
    this.carregar();
  }

  carregar(): void {
    this.loading.set(true);
    this.error.set('');
    const filtros = this.filtros.getRawValue();

    this.service
      .listar({
        page: this.page(),
        size: this.size,
        q: filtros.q,
        categoria: filtros.categoria
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (result) => {
          this.livros.set(result.content ?? []);
          this.totalPages.set(result.totalPages ?? 0);
          this.totalElements.set(result.totalElements ?? 0);
          this.page.set(result.number ?? this.page());
          this.loading.set(false);
        },
        error: (err: unknown) => {
          this.error.set(mensagemErro(err, 'Não foi possível carregar os livros.'));
          this.livros.set([]);
          this.loading.set(false);
        }
      });
  }

  aplicarFiltros(): void {
    this.page.set(0);
    this.carregar();
  }

  limparFiltros(): void {
    this.filtros.reset();
    this.page.set(0);
    this.carregar();
  }

  paginaAnterior(): void {
    if (this.page() > 0) {
      this.page.update((page) => page - 1);
      this.carregar();
    }
  }

  paginaProxima(): void {
    if (this.totalPages() > 0 && this.page() + 1 < this.totalPages()) {
      this.page.update((page) => page + 1);
      this.carregar();
    }
  }

  remover(livro: Livro): void {
    const confirmed = window.confirm(
      `Remover o livro "${livro.titulo}"? Esta ação não pode ser desfeita.`
    );
    if (!confirmed) return;

    this.removingId.set(livro.id);
    this.error.set('');
    this.service
      .remover(livro.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.removingId.set(null);
          this.carregar();
        },
        error: (err: unknown) => {
          this.removingId.set(null);
          this.error.set(mensagemErro(err, 'Não foi possível remover o livro.'));
        }
      });
  }
}
