import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { LivroRequest } from './livro.model';
import { LivroService } from './livro.service';
import { mensagemErro } from '../../shared/mensagem-erro';

@Component({
  selector: 'app-livro-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './livro-form.component.html',
  styleUrl: './livro-form.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class LivroFormComponent {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(LivroService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly id: number | null;
  readonly saving = signal(false);
  readonly loading = signal(false);
  readonly error = signal('');

  readonly form = this.fb.group({
    titulo: ['', [Validators.required, Validators.maxLength(255)]],
    autor: ['', [Validators.required, Validators.maxLength(255)]],
    isbn: ['', [Validators.maxLength(32)]],
    editora: ['', [Validators.maxLength(150)]],
    anoPublicacao: [null as number | null, [Validators.min(0), Validators.max(3000)]],
    categoria: ['', [Validators.maxLength(100)]],
    quantidadeTotal: [
      1 as number | null,
      [Validators.required, Validators.min(0), Validators.pattern(/^\d+$/)]
    ]
  });

  constructor() {
    const rawId = this.route.snapshot.paramMap.get('id');
    const parsedId = rawId ? Number(rawId) : null;
    this.id = parsedId !== null && Number.isInteger(parsedId) && parsedId > 0 ? parsedId : null;

    if (rawId && this.id === null) {
      void this.router.navigate(['/livros']);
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
        next: (livro) => {
          this.form.patchValue({
            titulo: livro.titulo,
            autor: livro.autor,
            isbn: livro.isbn ?? '',
            editora: livro.editora ?? '',
            anoPublicacao: livro.anoPublicacao,
            categoria: livro.categoria ?? '',
            quantidadeTotal: livro.quantidadeTotal
          });
          this.loading.set(false);
        },
        error: (err: unknown) => {
          this.error.set(mensagemErro(err, 'Não foi possível carregar o livro.'));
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
    const request: LivroRequest = {
      titulo: (raw.titulo ?? '').trim(),
      autor: (raw.autor ?? '').trim(),
      isbn: textoOuNull(raw.isbn),
      editora: textoOuNull(raw.editora),
      anoPublicacao: raw.anoPublicacao ?? null,
      categoria: textoOuNull(raw.categoria),
      quantidadeTotal: raw.quantidadeTotal ?? 0
    };

    this.saving.set(true);
    const operation =
      this.id === null ? this.service.criar(request) : this.service.atualizar(this.id, request);

    operation.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.saving.set(false);
        void this.router.navigate(['/livros']);
      },
      error: (err: unknown) => {
        this.saving.set(false);
        this.error.set(mensagemErro(err, 'Não foi possível salvar o livro.'));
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
