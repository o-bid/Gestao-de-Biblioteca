export type StatusEmprestimo = 'ATIVO' | 'DEVOLVIDO';

export interface Emprestimo {
  id: number;
  livroId: number;
  livroTitulo: string;
  livroAutor: string;
  leitorId: number;
  leitorNome: string;
  leitorEmail: string;
  dataEmprestimo: string;
  dataPrevistaDevolucao: string;
  dataDevolucao: string | null;
  status: StatusEmprestimo;
  atrasado: boolean;
  diasAtraso: number;
  criadoEm: string | null;
  atualizadoEm: string | null;
  versao: number;
}

export interface EmprestimoRequest {
  livroId: number;
  leitorId: number;
  dataEmprestimo: string | null;
  dataPrevistaDevolucao: string;
}
