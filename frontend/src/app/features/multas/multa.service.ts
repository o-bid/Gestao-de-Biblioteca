import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PageResponse } from '../livros/livro.model';
import { Multa, StatusMulta } from './multa.model';

export interface ListarMultasOptions {
  page?: number;
  size?: number;
  q?: string;
  status?: StatusMulta;
  sort?: string;
}

@Injectable({ providedIn: 'root' })
export class MultaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/api/multas`;

  listar(options: ListarMultasOptions = {}): Observable<PageResponse<Multa>> {
    let params = new HttpParams()
      .set('page', options.page ?? 0)
      .set('size', options.size ?? 20)
      .set('sort', options.sort ?? 'criadoEm,desc');

    const q = options.q?.trim();
    if (q) params = params.set('q', q);
    if (options.status) params = params.set('status', options.status);

    return this.http.get<PageResponse<Multa>>(this.baseUrl, { params });
  }

  buscar(id: number): Observable<Multa> {
    return this.http.get<Multa>(`${this.baseUrl}/${id}`);
  }

  pagar(id: number): Observable<Multa> {
    return this.http.post<Multa>(`${this.baseUrl}/${id}/pagamento`, {});
  }
}
