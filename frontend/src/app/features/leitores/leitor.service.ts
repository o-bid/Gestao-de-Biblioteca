import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../livros/livro.model';
import { Leitor, LeitorRequest } from './leitor.model';

export interface ListarLeitoresOptions {
  page?: number;
  size?: number;
  q?: string;
  ativo?: boolean;
  sort?: string;
}

@Injectable({ providedIn: 'root' })
export class LeitorService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/api/leitores`;

  listar(options: ListarLeitoresOptions = {}): Observable<PageResponse<Leitor>> {
    let params = new HttpParams()
      .set('page', options.page ?? 0)
      .set('size', options.size ?? 20)
      .set('sort', options.sort ?? 'nome,asc');

    const q = options.q?.trim();
    if (q) params = params.set('q', q);
    if (options.ativo !== undefined) params = params.set('ativo', options.ativo);

    return this.http.get<PageResponse<Leitor>>(this.baseUrl, { params });
  }

  buscar(id: number): Observable<Leitor> {
    return this.http.get<Leitor>(`${this.baseUrl}/${id}`);
  }

  criar(request: LeitorRequest): Observable<Leitor> {
    return this.http.post<Leitor>(this.baseUrl, request);
  }

  atualizar(id: number, request: LeitorRequest): Observable<Leitor> {
    return this.http.put<Leitor>(`${this.baseUrl}/${id}`, request);
  }

  remover(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
