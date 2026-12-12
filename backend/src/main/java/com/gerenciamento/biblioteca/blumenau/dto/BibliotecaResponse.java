package com.gerenciamento.biblioteca.blumenau.dto;

import java.time.Instant;

public record BibliotecaResponse(
        Long id,
        String titulo,
        String autor,
        String isbn,
        String editora,
        Integer anoPublicacao,
        String categoria,
        int quantidadeTotal,
        int quantidadeDisponivel,
        Instant criadoEm,
        Instant atualizadoEm,
        long versao) {}
