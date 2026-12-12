import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Livro, LivroRequest, PageResponse } from './livro.model';

export interface ListarLivrosOptions {
  page?: number;
  size?: number;
  q?: string;
  categoria?: string;
  sort?: string;
}

@Injectable({ providedIn: 'root' })
export class LivroService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/api/biblioteca`;

  listar(options: ListarLivrosOptions = {}): Observable<PageResponse<Livro>> {
    let params = new HttpParams()
      .set('page', options.page ?? 0)
      .set('size', options.size ?? 20)
      .set('sort', options.sort ?? 'titulo,asc');

    const q = options.q?.trim();
    const categoria = options.categoria?.trim();
    if (q) params = params.set('q', q);
    if (categoria) params = params.set('categoria', categoria);

    return this.http.get<PageResponse<Livro>>(this.baseUrl, { params });
  }

  buscar(id: number): Observable<Livro> {
    return this.http.get<Livro>(`${this.baseUrl}/${id}`);
  }

  criar(request: LivroRequest): Observable<Livro> {
    return this.http.post<Livro>(this.baseUrl, request);
  }

  atualizar(id: number, request: LivroRequest): Observable<Livro> {
    return this.http.put<Livro>(`${this.baseUrl}/${id}`, request);
  }

  remover(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
