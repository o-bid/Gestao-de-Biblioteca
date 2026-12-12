import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators
} from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { mensagemErro } from '../../shared/mensagem-erro';

@Component({
  selector: 'app-cadastro',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './cadastro.component.html',
  styleUrl: './cadastro.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CadastroComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly destroyRef = inject(DestroyRef);

  readonly saving = signal(false);
  readonly error = signal('');
  readonly concluido = signal(false);
  readonly emailCadastrado = signal('');

  readonly form = this.fb.nonNullable.group(
    {
      nome: ['', [Validators.required, Validators.maxLength(255)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
      senha: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
      confirmarSenha: ['', [Validators.required]]
    },
    { validators: senhasIguais }
  );

  submit(): void {
    if (this.saving()) return;
    this.error.set('');

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    this.saving.set(true);
    this.auth
      .cadastrar({
        nome: raw.nome.trim(),
        email: raw.email.trim(),
        senha: raw.senha
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (usuario) => {
          this.saving.set(false);
          this.emailCadastrado.set(usuario.email);
          this.concluido.set(true);
        },
        error: (err: unknown) => {
          this.saving.set(false);
          this.error.set(mensagemErro(err, 'Não foi possível enviar o cadastro.'));
        }
      });
  }

  campoInvalido(name: 'nome' | 'email' | 'senha' | 'confirmarSenha'): boolean {
    const control = this.form.controls[name];
    return control.invalid && (control.dirty || control.touched);
  }

  get senhasDiferentes(): boolean {
    return (
      this.form.hasError('senhasDiferentes') &&
      (this.form.controls.confirmarSenha.dirty || this.form.controls.confirmarSenha.touched)
    );
  }
}

const senhasIguais: ValidatorFn = (group: AbstractControl): ValidationErrors | null => {
  const senha = group.get('senha')?.value;
  const confirmar = group.get('confirmarSenha')?.value;
  return senha && confirmar && senha !== confirmar ? { senhasDiferentes: true } : null;
};
