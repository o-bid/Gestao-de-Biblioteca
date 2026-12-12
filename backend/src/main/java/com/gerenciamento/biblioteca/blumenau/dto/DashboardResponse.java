package com.gerenciamento.biblioteca.blumenau.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        long titulos,
        long exemplaresTotal,
        long exemplaresDisponiveis,
        long emprestimosAtivos,
        long emprestimosAtrasados,
        long emprestimosDevolvidos,
        long leitoresAtivos,
        long leitoresTotal,
        long usuariosPendentes,
        long multasPendentes,
        long multasPagas,
        BigDecimal valorMultasPendentes,
        List<EmprestimoResponse> ultimosEmprestimos,
        List<MultaResponse> ultimasMultas) {}
