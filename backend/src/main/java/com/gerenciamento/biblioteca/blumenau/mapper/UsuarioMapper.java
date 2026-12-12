package com.gerenciamento.biblioteca.blumenau.mapper;

import com.gerenciamento.biblioteca.blumenau.dto.UsuarioResponse;
import com.gerenciamento.biblioteca.blumenau.model.UsuarioModel;

public final class UsuarioMapper {

    private UsuarioMapper() {}

    public static UsuarioResponse toResponse(UsuarioModel model) {
        return new UsuarioResponse(
                model.getId(),
                model.getNome(),
                model.getEmail(),
                model.getRole(),
                model.isAtivo(),
                model.getCriadoEm(),
                model.getAtualizadoEm(),
                model.getVersao());
    }
}
