import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CadastroRequest, LoginRequest, LoginResponse, Usuario } from './auth.model';
import { clearSession, readToken, readUsuario, saveSession } from './auth-storage';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly baseUrl = `${environment.apiUrl}/api/auth`;

  readonly token = signal<string | null>(readToken());
  readonly usuario = signal<Usuario | null>(readUsuario());
  readonly isAuthenticated = computed(() => this.token() !== null);
  readonly isAdmin = computed(() => this.usuario()?.role === 'ADMIN');

  constructor() {
    window.addEventListener('auth:expired', () => {
      this.token.set(null);
      this.usuario.set(null);
    });
  }

  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.baseUrl}/login`, request).pipe(
      tap((response) => {
        saveSession(response.token, response.usuario);
        this.token.set(response.token);
        this.usuario.set(response.usuario);
      })
    );
  }

  cadastrar(request: CadastroRequest): Observable<Usuario> {
    return this.http.post<Usuario>(`${this.baseUrl}/cadastro`, request);
  }

  sair(): void {
    clearSession();
    this.token.set(null);
    this.usuario.set(null);
    void this.router.navigate(['/login']);
  }

  atualizarUsuario(usuario: Usuario): void {
    const token = this.token();
    if (token) {
      saveSession(token, usuario);
    }
    this.usuario.set(usuario);
  }
}
