package com.gerenciamento.biblioteca.blumenau.dto;

public record LivroResponse(
        Long id,
        String titulo,
        String autor,
        String isbn,
        String editora,
        Integer anoPublicacao,
        String categoria,
        int quantidadeTotal,
        int quantidadeDisponivel,
        java.time.Instant criadoEm,
        java.time.Instant atualizadoEm) {}
