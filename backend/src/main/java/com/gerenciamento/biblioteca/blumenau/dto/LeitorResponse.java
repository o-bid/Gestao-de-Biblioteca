package com.gerenciamento.biblioteca.blumenau.dto;

import java.time.Instant;

public record LeitorResponse(
        Long id,
        String nome,
        String email,
        String telefone,
        String documento,
        boolean ativo,
        Instant criadoEm,
        Instant atualizadoEm,
        long versao) {}
