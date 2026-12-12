package com.gerenciamento.biblioteca.blumenau.dto;

import com.gerenciamento.biblioteca.blumenau.model.RoleUsuario;
import java.time.Instant;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        RoleUsuario role,
        boolean ativo,
        Instant criadoEm,
        Instant atualizadoEm,
        long versao) {}
