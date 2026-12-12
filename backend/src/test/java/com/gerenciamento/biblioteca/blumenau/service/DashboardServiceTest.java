package com.gerenciamento.biblioteca.blumenau.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.gerenciamento.biblioteca.blumenau.model.StatusEmprestimo;
import com.gerenciamento.biblioteca.blumenau.model.StatusMulta;
import com.gerenciamento.biblioteca.blumenau.repository.BibliotecaRepository;
import com.gerenciamento.biblioteca.blumenau.repository.EmprestimoRepository;
import com.gerenciamento.biblioteca.blumenau.repository.LeitorRepository;
import com.gerenciamento.biblioteca.blumenau.repository.MultaRepository;
import com.gerenciamento.biblioteca.blumenau.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private BibliotecaRepository bibliotecaRepository;

    @Mock
    private EmprestimoRepository emprestimoRepository;

    @Mock
    private LeitorRepository leitorRepository;

    @Mock
    private MultaRepository multaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    private DashboardService service;

    @BeforeEach
    void setUp() {
        service = new DashboardService(
                bibliotecaRepository,
                emprestimoRepository,
                leitorRepository,
                multaRepository,
                usuarioRepository);
    }

    @Test
    void resumoAgregaIndicadoresDoAcervo() {
        when(bibliotecaRepository.count()).thenReturn(10L);
        when(bibliotecaRepository.somarQuantidadeTotal()).thenReturn(22L);
        when(bibliotecaRepository.somarQuantidadeDisponivel()).thenReturn(17L);
        when(emprestimoRepository.countByStatus(StatusEmprestimo.ATIVO)).thenReturn(5L);
        when(emprestimoRepository.countByStatusAndDataPrevistaDevolucaoBefore(
                        StatusEmprestimo.ATIVO, LocalDate.now()))
                .thenReturn(2L);
        when(emprestimoRepository.countByStatus(StatusEmprestimo.DEVOLVIDO)).thenReturn(5L);
        when(leitorRepository.countByAtivoTrue()).thenReturn(5L);
        when(leitorRepository.count()).thenReturn(6L);
        when(usuarioRepository.countByAtivoFalse()).thenReturn(1L);
        when(multaRepository.countByStatus(StatusMulta.PENDENTE)).thenReturn(2L);
        when(multaRepository.countByStatus(StatusMulta.PAGA)).thenReturn(1L);
        when(multaRepository.somarValorPorStatus(StatusMulta.PENDENTE))
                .thenReturn(new BigDecimal("30.00"));
        when(emprestimoRepository.findTop5ByOrderByCriadoEmDesc()).thenReturn(List.of());
        when(multaRepository.findTop5ByOrderByCriadoEmDesc()).thenReturn(List.of());

        var response = service.resumo();

        assertThat(response.titulos()).isEqualTo(10);
        assertThat(response.exemplaresTotal()).isEqualTo(22);
        assertThat(response.exemplaresDisponiveis()).isEqualTo(17);
        assertThat(response.emprestimosAtivos()).isEqualTo(5);
        assertThat(response.emprestimosAtrasados()).isEqualTo(2);
        assertThat(response.emprestimosDevolvidos()).isEqualTo(5);
        assertThat(response.leitoresAtivos()).isEqualTo(5);
        assertThat(response.leitoresTotal()).isEqualTo(6);
        assertThat(response.usuariosPendentes()).isEqualTo(1);
        assertThat(response.multasPendentes()).isEqualTo(2);
        assertThat(response.multasPagas()).isEqualTo(1);
        assertThat(response.valorMultasPendentes()).isEqualByComparingTo("30.00");
        assertThat(response.ultimosEmprestimos()).isEmpty();
        assertThat(response.ultimasMultas()).isEmpty();
    }
}
