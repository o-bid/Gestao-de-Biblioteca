import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { mensagemErro } from '../../shared/mensagem-erro';
import { LeitorRequest } from './leitor.model';
import { LeitorService } from './leitor.service';

@Component({
  selector: 'app-leitor-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './leitor-form.component.html',
  styleUrl: './leitor-form.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class LeitorFormComponent {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(LeitorService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly id: number | null;
  readonly saving = signal(false);
  readonly loading = signal(false);
  readonly error = signal('');

  readonly form = this.fb.group({
    nome: ['', [Validators.required, Validators.maxLength(255)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
    telefone: ['', [Validators.maxLength(30)]],
    documento: ['', [Validators.maxLength(32)]],
    ativo: [true]
  });

  constructor() {
    const rawId = this.route.snapshot.paramMap.get('id');
    const parsedId = rawId ? Number(rawId) : null;
    this.id = parsedId !== null && Number.isInteger(parsedId) && parsedId > 0 ? parsedId : null;

    if (rawId && this.id === null) {
      void this.router.navigate(['/leitores']);
      return;
    }

    if (this.id !== null) {
      this.carregar(this.id);
    }
  }

  get editando(): boolean {
    return this.id !== null;
  }

  carregar(id: number): void {
    this.loading.set(true);
    this.error.set('');
    this.service
      .buscar(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (leitor) => {
          this.form.patchValue({
            nome: leitor.nome,
            email: leitor.email,
            telefone: leitor.telefone ?? '',
            documento: leitor.documento ?? '',
            ativo: leitor.ativo
          });
          this.loading.set(false);
        },
        error: (err: unknown) => {
          this.error.set(mensagemErro(err, 'Não foi possível carregar o leitor.'));
          this.loading.set(false);
        }
      });
  }

  submit(): void {
    if (this.saving() || this.loading()) return;
    this.error.set('');
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const request: LeitorRequest = {
      nome: (raw.nome ?? '').trim(),
      email: (raw.email ?? '').trim(),
      telefone: textoOuNull(raw.telefone),
      documento: textoOuNull(raw.documento),
      ativo: raw.ativo ?? true
    };

    this.saving.set(true);
    const operation =
      this.id === null ? this.service.criar(request) : this.service.atualizar(this.id, request);

    operation.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.saving.set(false);
        void this.router.navigate(['/leitores']);
      },
      error: (err: unknown) => {
        this.saving.set(false);
        this.error.set(mensagemErro(err, 'Não foi possível salvar o leitor.'));
      }
    });
  }

  campoInvalido(name: keyof typeof this.form.controls): boolean {
    const control = this.form.controls[name];
    return control.invalid && (control.dirty || control.touched);
  }
}

function textoOuNull(value: string | null | undefined): string | null {
  const trimmed = value?.trim() ?? '';
  return trimmed ? trimmed : null;
}
