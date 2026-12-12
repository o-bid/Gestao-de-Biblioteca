import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../livros/livro.model';
import { RoleUsuario, Usuario, UsuarioRequest } from '../../core/auth/auth.model';

export interface ListarUsuariosOptions {
  page?: number;
  size?: number;
  q?: string;
  role?: RoleUsuario;
  ativo?: boolean;
  sort?: string;
}

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/api/usuarios`;

  listar(options: ListarUsuariosOptions = {}): Observable<PageResponse<Usuario>> {
    let params = new HttpParams()
      .set('page', options.page ?? 0)
      .set('size', options.size ?? 20)
      .set('sort', options.sort ?? 'nome,asc');

    const q = options.q?.trim();
    if (q) params = params.set('q', q);
    if (options.role) params = params.set('role', options.role);
    if (options.ativo !== undefined) params = params.set('ativo', options.ativo);

    return this.http.get<PageResponse<Usuario>>(this.baseUrl, { params });
  }

  buscar(id: number): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.baseUrl}/${id}`);
  }

  criar(request: UsuarioRequest): Observable<Usuario> {
    return this.http.post<Usuario>(this.baseUrl, request);
  }

  atualizar(id: number, request: UsuarioRequest): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.baseUrl}/${id}`, request);
  }

  remover(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  definirAtivo(id: number, ativo: boolean): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.baseUrl}/${id}/ativo`, null, {
      params: new HttpParams().set('ativo', ativo)
    });
  }
}
