package com.gerenciamento.biblioteca.blumenau.mapper;

import com.gerenciamento.biblioteca.blumenau.dto.LeitorResponse;
import com.gerenciamento.biblioteca.blumenau.model.LeitorModel;

public final class LeitorMapper {

    private LeitorMapper() {}

    public static LeitorResponse toResponse(LeitorModel model) {
        return new LeitorResponse(
                model.getId(),
                model.getNome(),
                model.getEmail(),
                model.getTelefone(),
                model.getDocumento(),
                model.isAtivo(),
                model.getCriadoEm(),
                model.getAtualizadoEm(),
                model.getVersao());
    }
}
