package com.gerenciamento.dto;

public record LivroRequest (
        @NotBlank @Size(max = 255) String titulo,
        @NotBlank @Size(max = 255) String autor,
        @Size(max = 32) String isbn,
        @Size(max = 150) String editora,
        @Min(0) @Max(3000) Integer anoPublicacao,
        @Size(max = 100) String categoria,
        @Min(0) Integer quantidadeTotal
) {
}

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
        java.time.Instant atualizadoEm
) {
}