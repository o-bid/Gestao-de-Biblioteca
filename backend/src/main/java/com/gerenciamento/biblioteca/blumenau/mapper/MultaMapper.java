package com.gerenciamento.biblioteca.blumenau.mapper;

import com.gerenciamento.biblioteca.blumenau.dto.MultaResponse;
import com.gerenciamento.biblioteca.blumenau.model.MultaModel;

public final class MultaMapper {

    private MultaMapper() {}

    public static MultaResponse toResponse(MultaModel model) {
        return new MultaResponse(
                model.getId(),
                model.getEmprestimo().getId(),
                model.getEmprestimo().getLivro().getTitulo(),
                model.getLeitor().getId(),
                model.getLeitor().getNome(),
                model.getLeitor().getEmail(),
                model.getDiasAtraso(),
                model.getValor(),
                model.getStatus(),
                model.getDataPagamento(),
                model.getCriadoEm(),
                model.getAtualizadoEm(),
                model.getVersao());
    }
}
