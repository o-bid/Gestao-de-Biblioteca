package com.gerenciamento.biblioteca.blumenau.service;

import com.gerenciamento.biblioteca.blumenau.dto.DashboardResponse;
import com.gerenciamento.biblioteca.blumenau.mapper.EmprestimoMapper;
import com.gerenciamento.biblioteca.blumenau.mapper.MultaMapper;
import com.gerenciamento.biblioteca.blumenau.model.StatusEmprestimo;
import com.gerenciamento.biblioteca.blumenau.model.StatusMulta;
import com.gerenciamento.biblioteca.blumenau.repository.BibliotecaRepository;
import com.gerenciamento.biblioteca.blumenau.repository.EmprestimoRepository;
import com.gerenciamento.biblioteca.blumenau.repository.LeitorRepository;
import com.gerenciamento.biblioteca.blumenau.repository.MultaRepository;
import com.gerenciamento.biblioteca.blumenau.repository.UsuarioRepository;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final BibliotecaRepository bibliotecaRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final LeitorRepository leitorRepository;
    private final MultaRepository multaRepository;
    private final UsuarioRepository usuarioRepository;

    public DashboardService(
            BibliotecaRepository bibliotecaRepository,
            EmprestimoRepository emprestimoRepository,
            LeitorRepository leitorRepository,
            MultaRepository multaRepository,
            UsuarioRepository usuarioRepository) {
        this.bibliotecaRepository = bibliotecaRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.leitorRepository = leitorRepository;
        this.multaRepository = multaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse resumo() {
        return new DashboardResponse(
                bibliotecaRepository.count(),
                bibliotecaRepository.somarQuantidadeTotal(),
                bibliotecaRepository.somarQuantidadeDisponivel(),
                emprestimoRepository.countByStatus(StatusEmprestimo.ATIVO),
                emprestimoRepository.countByStatusAndDataPrevistaDevolucaoBefore(
                        StatusEmprestimo.ATIVO, LocalDate.now()),
                emprestimoRepository.countByStatus(StatusEmprestimo.DEVOLVIDO),
                leitorRepository.countByAtivoTrue(),
                leitorRepository.count(),
                usuarioRepository.countByAtivoFalse(),
                multaRepository.countByStatus(StatusMulta.PENDENTE),
                multaRepository.countByStatus(StatusMulta.PAGA),
                multaRepository.somarValorPorStatus(StatusMulta.PENDENTE),
                emprestimoRepository.findTop5ByOrderByCriadoEmDesc().stream()
                        .map(EmprestimoMapper::toResponse)
                        .toList(),
                multaRepository.findTop5ByOrderByCriadoEmDesc().stream()
                        .map(MultaMapper::toResponse)
                        .toList());
    }
}
