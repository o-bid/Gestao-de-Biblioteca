export interface Leitor {
  id: number;
  nome: string;
  email: string;
  telefone: string | null;
  documento: string | null;
  ativo: boolean;
  criadoEm: string | null;
  atualizadoEm: string | null;
  versao: number;
}

export interface LeitorRequest {
  nome: string;
  email: string;
  telefone: string | null;
  documento: string | null;
  ativo: boolean;
}
