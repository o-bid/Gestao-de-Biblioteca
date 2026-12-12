package com.gerenciamento.biblioteca.blumenau.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public record EmprestimoRequest(
        @NotNull(message = "Livro é obrigatório") @Positive(message = "Livro inválido") Long livroId,
        @NotNull(message = "Leitor é obrigatório") @Positive(message = "Leitor inválido") Long leitorId,
        LocalDate dataEmprestimo,
        @NotNull(message = "Data prevista de devolução é obrigatória") LocalDate dataPrevistaDevolucao) {}
