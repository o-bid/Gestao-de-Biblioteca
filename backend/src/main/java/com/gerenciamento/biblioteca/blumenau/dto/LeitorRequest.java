package com.gerenciamento.biblioteca.blumenau.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LeitorRequest(
        @NotBlank(message = "Nome é obrigatório")
                @Size(max = 255, message = "Nome deve ter no máximo 255 caracteres")
                String nome,
        @NotBlank(message = "E-mail é obrigatório")
                @Email(message = "E-mail inválido")
                @Size(max = 255, message = "E-mail deve ter no máximo 255 caracteres")
                String email,
        @Size(max = 30, message = "Telefone deve ter no máximo 30 caracteres") String telefone,
        @Size(max = 32, message = "Documento deve ter no máximo 32 caracteres") String documento,
        Boolean ativo) {}
