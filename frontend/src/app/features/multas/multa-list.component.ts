import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { mensagemErro } from '../../shared/mensagem-erro';
import { Multa, StatusMulta } from './multa.model';
import { MultaService } from './multa.service';

@Component({
  selector: 'app-multa-list',
  imports: [ReactiveFormsModule],
  templateUrl: './multa-list.component.html',
  styleUrl: './multa-list.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class MultaListComponent {
  private readonly service = inject(MultaService);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  readonly multas = signal<Multa[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly page = signal(0);
  readonly size = 20;
  readonly totalPages = signal(0);
  readonly totalElements = signal(0);
  readonly payingId = signal<number | null>(null);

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
          this.multas.set(result.content ?? []);
          this.totalPages.set(result.totalPages ?? 0);
          this.totalElements.set(result.totalElements ?? 0);
          this.page.set(result.number ?? this.page());
          this.loading.set(false);
        },
        error: (err: unknown) => {
          this.error.set(mensagemErro(err, 'Não foi possível carregar as multas.'));
          this.multas.set([]);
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

  pagar(multa: Multa): void {
    const confirmed = window.confirm(
      `Registrar o pagamento de ${this.formatarValor(multa.valor)} para ${multa.leitorNome}?`
    );
    if (!confirmed) return;

    this.payingId.set(multa.id);
    this.error.set('');
    this.service
      .pagar(multa.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.payingId.set(null);
          this.carregar();
        },
        error: (err: unknown) => {
          this.payingId.set(null);
          this.error.set(mensagemErro(err, 'Não foi possível registrar o pagamento.'));
        }
      });
  }

  formatarValor(value: number): string {
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(value ?? 0);
  }

  formatarData(value: string | null): string {
    if (!value) return '—';
    const [ano, mes, dia] = value.split('-');
    return ano && mes && dia ? `${dia}/${mes}/${ano}` : value;
  }

  private statusSelecionado(value: string): StatusMulta | undefined {
    if (value === 'PENDENTE' || value === 'PAGA') return value;
    return undefined;
  }
}
