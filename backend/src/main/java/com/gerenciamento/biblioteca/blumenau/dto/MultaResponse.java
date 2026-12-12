package com.gerenciamento.biblioteca.blumenau.dto;

import com.gerenciamento.biblioteca.blumenau.model.StatusMulta;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record MultaResponse(
        Long id,
        Long emprestimoId,
        String livroTitulo,
        Long leitorId,
        String leitorNome,
        String leitorEmail,
        int diasAtraso,
        BigDecimal valor,
        StatusMulta status,
        LocalDate dataPagamento,
        Instant criadoEm,
        Instant atualizadoEm,
        long versao) {}
