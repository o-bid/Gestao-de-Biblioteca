package com.gerenciamento.biblioteca.blumenau.dto;

import com.gerenciamento.biblioteca.blumenau.model.StatusEmprestimo;
import java.time.Instant;
import java.time.LocalDate;

public record EmprestimoResponse(
        Long id,
        Long livroId,
        String livroTitulo,
        String livroAutor,
        Long leitorId,
        String leitorNome,
        String leitorEmail,
        LocalDate dataEmprestimo,
        LocalDate dataPrevistaDevolucao,
        LocalDate dataDevolucao,
        StatusEmprestimo status,
        boolean atrasado,
        long diasAtraso,
        Instant criadoEm,
        Instant atualizadoEm,
        long versao) {}
