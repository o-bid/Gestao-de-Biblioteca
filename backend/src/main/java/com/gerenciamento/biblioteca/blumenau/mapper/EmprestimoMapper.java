package com.gerenciamento.biblioteca.blumenau.mapper;

import com.gerenciamento.biblioteca.blumenau.dto.EmprestimoResponse;
import com.gerenciamento.biblioteca.blumenau.model.EmprestimoModel;
import com.gerenciamento.biblioteca.blumenau.model.StatusEmprestimo;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class EmprestimoMapper {

    private EmprestimoMapper() {}

    public static EmprestimoResponse toResponse(EmprestimoModel model) {
        LocalDate hoje = LocalDate.now();
        boolean atrasado = model.getStatus() == StatusEmprestimo.ATIVO
                && model.getDataPrevistaDevolucao() != null
                && model.getDataPrevistaDevolucao().isBefore(hoje);
        long diasAtraso = atrasado
                ? ChronoUnit.DAYS.between(model.getDataPrevistaDevolucao(), hoje)
                : 0L;

        return new EmprestimoResponse(
                model.getId(),
                model.getLivro().getId(),
                model.getLivro().getTitulo(),
                model.getLivro().getAutor(),
                model.getLeitor().getId(),
                model.getLeitor().getNome(),
                model.getLeitor().getEmail(),
                model.getDataEmprestimo(),
                model.getDataPrevistaDevolucao(),
                model.getDataDevolucao(),
                model.getStatus(),
                atrasado,
                diasAtraso,
                model.getCriadoEm(),
                model.getAtualizadoEm(),
                model.getVersao());
    }
}
