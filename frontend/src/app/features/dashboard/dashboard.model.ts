import { Emprestimo } from '../emprestimos/emprestimo.model';
import { Multa } from '../multas/multa.model';

export interface DashboardResumo {
  titulos: number;
  exemplaresTotal: number;
  exemplaresDisponiveis: number;
  emprestimosAtivos: number;
  emprestimosAtrasados: number;
  emprestimosDevolvidos: number;
  leitoresAtivos: number;
  leitoresTotal: number;
  usuariosPendentes: number;
  multasPendentes: number;
  multasPagas: number;
  valorMultasPendentes: number;
  ultimosEmprestimos: Emprestimo[];
  ultimasMultas: Multa[];
}
