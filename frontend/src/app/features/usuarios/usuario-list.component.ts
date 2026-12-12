import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { RoleUsuario, Usuario } from '../../core/auth/auth.model';
import { mensagemErro } from '../../shared/mensagem-erro';
import { UsuarioService } from './usuario.service';

@Component({
  selector: 'app-usuario-list',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './usuario-list.component.html',
  styleUrl: './usuario-list.component.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class UsuarioListComponent {
  private readonly service = inject(UsuarioService);
  private readonly auth = inject(AuthService);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  readonly usuarios = signal<Usuario[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly page = signal(0);
  readonly size = 20;
  readonly totalPages = signal(0);
  readonly totalElements = signal(0);
  readonly removingId = signal<number | null>(null);
  readonly alternandoId = signal<number | null>(null);
  readonly usuarioAtualId = this.auth.usuario()?.id ?? null;

  readonly filtros = this.fb.nonNullable.group({
    q: '',
    role: '',
    ativo: ''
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
        role: this.roleSelecionado(filtros.role),
        ativo: this.ativoSelecionado(filtros.ativo)
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (result) => {
          this.usuarios.set(result.content ?? []);
          this.totalPages.set(result.totalPages ?? 0);
          this.totalElements.set(result.totalElements ?? 0);
          this.page.set(result.number ?? this.page());
          this.loading.set(false);
        },
        error: (err: unknown) => {
          this.error.set(mensagemErro(err, 'Não foi possível carregar os usuários.'));
          this.usuarios.set([]);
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

  remover(usuario: Usuario): void {
    const confirmed = window.confirm(
      `Remover o usuário "${usuario.nome}"? Esta ação não pode ser desfeita.`
    );
    if (!confirmed) return;

    this.removingId.set(usuario.id);
    this.error.set('');
    this.service
      .remover(usuario.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.removingId.set(null);
          this.carregar();
        },
        error: (err: unknown) => {
          this.removingId.set(null);
          this.error.set(mensagemErro(err, 'Não foi possível remover o usuário.'));
        }
      });
  }

  rotuloRole(role: RoleUsuario): string {
    return role === 'ADMIN' ? 'Administrador' : 'Bibliotecário';
  }

  alternarAtivo(usuario: Usuario): void {
    const ativando = !usuario.ativo;
    const confirmed = window.confirm(
      ativando
        ? `Aprovar o cadastro de "${usuario.nome}" e liberar o acesso?`
        : `Desativar o acesso de "${usuario.nome}"?`
    );
    if (!confirmed) return;

    this.alternandoId.set(usuario.id);
    this.error.set('');
    this.service
      .definirAtivo(usuario.id, ativando)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.alternandoId.set(null);
          this.carregar();
        },
        error: (err: unknown) => {
          this.alternandoId.set(null);
          this.error.set(mensagemErro(err, 'Não foi possível alterar a situação do usuário.'));
        }
      });
  }

  private roleSelecionado(value: string): RoleUsuario | undefined {
    if (value === 'ADMIN' || value === 'BIBLIOTECARIO') return value;
    return undefined;
  }

  private ativoSelecionado(value: string): boolean | undefined {
    if (value === 'true') return true;
    if (value === 'false') return false;
    return undefined;
  }
}
