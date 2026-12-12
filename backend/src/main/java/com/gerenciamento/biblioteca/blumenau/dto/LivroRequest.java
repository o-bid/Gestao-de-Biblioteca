package com.gerenciamento.biblioteca.blumenau.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LivroRequest (
        @NotBlank @Size(max = 255) String titulo,
        @NotBlank @Size(max = 255) String autor,
        @Size(max = 32) String isbn,
        @Size(max = 150) String editora,
        @Min(0) @Max(3000) Integer anoPublicacao,
        @Size(max = 100) String categoria,
        @NotNull @Min(0) Integer quantidadeTotal
) {
}
