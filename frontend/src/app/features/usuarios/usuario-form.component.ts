import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { RoleUsuario, UsuarioRequest } from '../../core/auth/auth.model';
import { AuthService } from '../../core/auth/auth.service';
import { mensagemErro } from '../../shared/mensagem-erro';
import { UsuarioService } from './usuario.service';

@Component({
  selector: 'app-usuario-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './usuario-form.component.html',
  styleUrl: './usuario-form.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class UsuarioFormComponent {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(UsuarioService);
  private readonly auth = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly id: number | null;
  readonly saving = signal(false);
  readonly loading = signal(false);
  readonly error = signal('');

  readonly form = this.fb.nonNullable.group({
    nome: ['', [Validators.required, Validators.maxLength(255)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
    senha: ['', [Validators.minLength(8), Validators.maxLength(72)]],
    role: ['BIBLIOTECARIO' as RoleUsuario, [Validators.required]],
    ativo: [true]
  });

  constructor() {
    const rawId = this.route.snapshot.paramMap.get('id');
    const parsedId = rawId ? Number(rawId) : null;
    this.id = parsedId !== null && Number.isInteger(parsedId) && parsedId > 0 ? parsedId : null;

    if (rawId && this.id === null) {
      void this.router.navigate(['/usuarios']);
      return;
    }

    if (this.id !== null) {
      this.carregar(this.id);
    }
  }

  get editando(): boolean {
    return this.id !== null;
  }

  get editandoProprioUsuario(): boolean {
    return this.id !== null && this.id === this.auth.usuario()?.id;
  }

  carregar(id: number): void {
    this.loading.set(true);
    this.error.set('');
    this.service
      .buscar(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (usuario) => {
          this.form.patchValue({
            nome: usuario.nome,
            email: usuario.email,
            senha: '',
            role: usuario.role,
            ativo: usuario.ativo
          });
          this.loading.set(false);
        },
        error: (err: unknown) => {
          this.error.set(mensagemErro(err, 'Não foi possível carregar o usuário.'));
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
    const senha = raw.senha.trim();
    if (!this.editando && senha.length < 8) {
      this.error.set('Informe uma senha com pelo menos 8 caracteres.');
      return;
    }
    if (senha && senha.length < 8) {
      this.error.set('A senha deve ter pelo menos 8 caracteres.');
      return;
    }

    const request: UsuarioRequest = {
      nome: raw.nome.trim(),
      email: raw.email.trim(),
      senha: senha ? senha : null,
      role: raw.role,
      ativo: raw.ativo
    };

    this.saving.set(true);
    const operation =
      this.id === null ? this.service.criar(request) : this.service.atualizar(this.id, request);

    operation.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (usuario) => {
        this.saving.set(false);
        if (usuario.id === this.auth.usuario()?.id) {
          this.auth.atualizarUsuario(usuario);
        }
        void this.router.navigate(['/usuarios']);
      },
      error: (err: unknown) => {
        this.saving.set(false);
        this.error.set(mensagemErro(err, 'Não foi possível salvar o usuário.'));
      }
    });
  }

  campoInvalido(name: 'nome' | 'email' | 'senha'): boolean {
    const control = this.form.controls[name];
    return control.invalid && (control.dirty || control.touched);
  }
}
