import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { mensagemErro } from '../../shared/mensagem-erro';
import { Emprestimo, StatusEmprestimo } from './emprestimo.model';
import { EmprestimoService } from './emprestimo.service';

@Component({
  selector: 'app-emprestimo-list',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './emprestimo-list.component.html',
  styleUrl: './emprestimo-list.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class EmprestimoListComponent {
  private readonly service = inject(EmprestimoService);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  readonly emprestimos = signal<Emprestimo[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly page = signal(0);
  readonly size = 20;
  readonly totalPages = signal(0);
  readonly totalElements = signal(0);
  readonly returningId = signal<number | null>(null);

  readonly filtros = this.fb.nonNullable.group({
    q: '',
    status: ''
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
        status: this.statusSelecionado(filtros.status)
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (result) => {
          this.emprestimos.set(result.content ?? []);
          this.totalPages.set(result.totalPages ?? 0);
          this.totalElements.set(result.totalElements ?? 0);
          this.page.set(result.number ?? this.page());
          this.loading.set(false);
        },
        error: (err: unknown) => {
          this.error.set(mensagemErro(err, 'Não foi possível carregar os empréstimos.'));
          this.emprestimos.set([]);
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

  devolver(emprestimo: Emprestimo): void {
    const confirmed = window.confirm(
      `Registrar a devolução de "${emprestimo.livroTitulo}" por ${emprestimo.leitorNome}?`
    );
    if (!confirmed) return;

    this.returningId.set(emprestimo.id);
    this.error.set('');
    this.service
      .devolver(emprestimo.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.returningId.set(null);
          this.carregar();
        },
        error: (err: unknown) => {
          this.returningId.set(null);
          this.error.set(mensagemErro(err, 'Não foi possível registrar a devolução.'));
        }
      });
  }

  formatarData(value: string | null): string {
    if (!value) return '—';
    const [ano, mes, dia] = value.split('-');
    return ano && mes && dia ? `${dia}/${mes}/${ano}` : value;
  }

  private statusSelecionado(value: string): StatusEmprestimo | undefined {
    if (value === 'ATIVO' || value === 'DEVOLVIDO') return value;
    return undefined;
  }
}
