package com.gerenciamento.biblioteca.blumenau.mapper;

import com.gerenciamento.biblioteca.blumenau.dto.BibliotecaResponse;
import com.gerenciamento.biblioteca.blumenau.model.BibliotecaModel;

public final class BibliotecaMapper {

    private BibliotecaMapper() {}

    public static BibliotecaResponse toResponse(BibliotecaModel model) {
        return new BibliotecaResponse(
                model.getId(),
                model.getTitulo(),
                model.getAutor(),
                model.getIsbn(),
                model.getEditora(),
                model.getAnoPublicacao(),
                model.getCategoria(),
                model.getQuantidadeTotal(),
                model.getQuantidadeDisponivel(),
                model.getCriadoEm(),
                model.getAtualizadoEm(),
                model.getVersao());
    }
}
