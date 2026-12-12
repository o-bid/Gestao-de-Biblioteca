import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../livros/livro.model';
import { Emprestimo, EmprestimoRequest, StatusEmprestimo } from './emprestimo.model';

export interface ListarEmprestimosOptions {
  page?: number;
  size?: number;
  q?: string;
  status?: StatusEmprestimo;
  sort?: string;
}

@Injectable({ providedIn: 'root' })
export class EmprestimoService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/api/emprestimos`;

  listar(options: ListarEmprestimosOptions = {}): Observable<PageResponse<Emprestimo>> {
    let params = new HttpParams()
      .set('page', options.page ?? 0)
      .set('size', options.size ?? 20)
      .set('sort', options.sort ?? 'dataEmprestimo,desc');

    const q = options.q?.trim();
    if (q) params = params.set('q', q);
    if (options.status) params = params.set('status', options.status);

    return this.http.get<PageResponse<Emprestimo>>(this.baseUrl, { params });
  }

  buscar(id: number): Observable<Emprestimo> {
    return this.http.get<Emprestimo>(`${this.baseUrl}/${id}`);
  }

  criar(request: EmprestimoRequest): Observable<Emprestimo> {
    return this.http.post<Emprestimo>(this.baseUrl, request);
  }

  devolver(id: number): Observable<Emprestimo> {
    return this.http.post<Emprestimo>(`${this.baseUrl}/${id}/devolucao`, {});
  }
}
