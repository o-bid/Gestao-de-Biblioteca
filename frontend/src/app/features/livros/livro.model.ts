export interface Livro {
  id: number;
  titulo: string;
  autor: string;
  isbn: string | null;
  editora: string | null;
  anoPublicacao: number | null;
  categoria: string | null;
  quantidadeTotal: number;
  quantidadeDisponivel: number;
  criadoEm: string | null;
  atualizadoEm: string | null;
  versao: number;
}

export interface LivroRequest {
  titulo: string;
  autor: string;
  isbn: string | null;
  editora: string | null;
  anoPublicacao: number | null;
  categoria: string | null;
  quantidadeTotal: number;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

export type LivroCreateRequest = LivroRequest;
export type LivroUpdateRequest = LivroRequest;
