import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { mensagemErro } from '../../shared/mensagem-erro';
import { Livro } from '../livros/livro.model';
import { LivroService } from '../livros/livro.service';
import { Leitor } from '../leitores/leitor.model';
import { LeitorService } from '../leitores/leitor.service';
import { EmprestimoRequest } from './emprestimo.model';
import { EmprestimoService } from './emprestimo.service';

@Component({
  selector: 'app-emprestimo-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './emprestimo-form.component.html',
  styleUrl: './emprestimo-form.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class EmprestimoFormComponent {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(EmprestimoService);
  private readonly livroService = inject(LivroService);
  private readonly leitorService = inject(LeitorService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly livros = signal<Livro[]>([]);
  readonly leitores = signal<Leitor[]>([]);
  readonly loadingOptions = signal(true);
  readonly optionsError = signal('');
  readonly saving = signal(false);
  readonly error = signal('');
  readonly hoje = hojeISO();

  readonly form = this.fb.group({
    livroId: [null as number | null, [Validators.required]],
    leitorId: [null as number | null, [Validators.required]],
    dataEmprestimo: [hojeISO(), [Validators.required]],
    dataPrevistaDevolucao: [somarDiasISO(7), [Validators.required]]
  });

  constructor() {
    this.carregarOpcoes();
  }

  carregarOpcoes(): void {
    this.loadingOptions.set(true);
    this.optionsError.set('');

    forkJoin({
      livros: this.livroService.listar({ size: 100, sort: 'titulo,asc' }),
      leitores: this.leitorService.listar({ size: 100, ativo: true, sort: 'nome,asc' })
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: ({ livros, leitores }) => {
          this.livros.set((livros.content ?? []).filter((livro) => livro.quantidadeDisponivel > 0));
          this.leitores.set(leitores.content ?? []);
          this.loadingOptions.set(false);
        },
        error: (err: unknown) => {
          this.optionsError.set(
            mensagemErro(err, 'Não foi possível carregar livros e leitores para o empréstimo.')
          );
          this.loadingOptions.set(false);
        }
      });
  }

  submit(): void {
    if (this.saving() || this.loadingOptions()) return;
    this.error.set('');
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const dataEmprestimo = raw.dataEmprestimo ?? hojeISO();
    const dataPrevista = raw.dataPrevistaDevolucao ?? '';

    if (dataPrevista < dataEmprestimo) {
      this.error.set('A data prevista de devolução não pode ser anterior à data do empréstimo.');
      return;
    }

    const request: EmprestimoRequest = {
      livroId: raw.livroId ?? 0,
      leitorId: raw.leitorId ?? 0,
      dataEmprestimo,
      dataPrevistaDevolucao: dataPrevista
    };

    this.saving.set(true);
    this.service
      .criar(request)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.saving.set(false);
          void this.router.navigate(['/emprestimos']);
        },
        error: (err: unknown) => {
          this.saving.set(false);
          this.error.set(mensagemErro(err, 'Não foi possível registrar o empréstimo.'));
        }
      });
  }

  campoInvalido(name: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[name];
    return control.invalid && (control.dirty || control.touched);
  }
}

function hojeISO(): string {
  return dataParaISO(new Date());
}

function somarDiasISO(dias: number): string {
  const data = new Date();
  data.setDate(data.getDate() + dias);
  return dataParaISO(data);
}

function dataParaISO(data: Date): string {
  const ano = data.getFullYear();
  const mes = String(data.getMonth() + 1).padStart(2, '0');
  const dia = String(data.getDate()).padStart(2, '0');
  return `${ano}-${mes}-${dia}`;
}
