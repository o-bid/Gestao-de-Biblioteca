package com.gerenciamento.biblioteca.blumenau.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BibliotecaRequest(
        @NotBlank(message = "Título é obrigatório")
                @Size(max = 255, message = "Título deve ter no máximo 255 caracteres")
                String titulo,
        @NotBlank(message = "Autor é obrigatório")
                @Size(max = 255, message = "Autor deve ter no máximo 255 caracteres")
                String autor,
        @Size(max = 32, message = "ISBN deve ter no máximo 32 caracteres") String isbn,
        @Size(max = 150, message = "Editora deve ter no máximo 150 caracteres") String editora,
        @Min(value = 0, message = "Ano de publicação inválido")
                @Max(value = 3000, message = "Ano de publicação inválido")
                Integer anoPublicacao,
        @Size(max = 100, message = "Categoria deve ter no máximo 100 caracteres") String categoria,
        @NotNull(message = "Quantidade total é obrigatória")
                @Min(value = 0, message = "Quantidade total não pode ser negativa")
                Integer quantidadeTotal) {}
