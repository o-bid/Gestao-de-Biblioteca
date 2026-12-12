export type StatusMulta = 'PENDENTE' | 'PAGA';

export interface Multa {
  id: number;
  emprestimoId: number;
  livroTitulo: string;
  leitorId: number;
  leitorNome: string;
  leitorEmail: string;
  diasAtraso: number;
  valor: number;
  status: StatusMulta;
  dataPagamento: string | null;
  criadoEm: string | null;
  atualizadoEm: string | null;
  versao: number;
}
