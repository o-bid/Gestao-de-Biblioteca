package com.gerenciamento.biblioteca.blumenau.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.gerenciamento.biblioteca.blumenau.exception.ConflictException;
import com.gerenciamento.biblioteca.blumenau.model.BibliotecaModel;
import com.gerenciamento.biblioteca.blumenau.model.EmprestimoModel;
import com.gerenciamento.biblioteca.blumenau.model.LeitorModel;
import com.gerenciamento.biblioteca.blumenau.model.MultaModel;
import com.gerenciamento.biblioteca.blumenau.model.StatusMulta;
import com.gerenciamento.biblioteca.blumenau.repository.MultaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MultaServiceTest {

    @Mock
    private MultaRepository repository;

    private MultaService service;

    @BeforeEach
    void setUp() {
        service = new MultaService(repository);
    }

    @Test
    void pagarMarcaMultaComoPaga() {
        MultaModel multa = multa(StatusMulta.PENDENTE);
        when(repository.findById(5L)).thenReturn(Optional.of(multa));
        when(repository.save(any(MultaModel.class))).thenAnswer(i -> i.getArgument(0));

        var response = service.pagar(5L);

        assertThat(response.status()).isEqualTo(StatusMulta.PAGA);
        assertThat(response.dataPagamento()).isEqualTo(LocalDate.now());
    }

    @Test
    void pagarRejeitaMultaJaPaga() {
        MultaModel multa = multa(StatusMulta.PAGA);
        multa.setDataPagamento(LocalDate.now().minusDays(1));
        when(repository.findById(5L)).thenReturn(Optional.of(multa));

        assertThatThrownBy(() -> service.pagar(5L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("já foi paga");
    }

    @Test
    void registrarMultaCalculaValorPorDiaDeAtraso() {
        EmprestimoModel emprestimo = emprestimo();
        when(repository.existsByEmprestimoId(10L)).thenReturn(false);
        when(repository.save(any(MultaModel.class))).thenAnswer(i -> {
            MultaModel entity = i.getArgument(0);
            entity.setId(7L);
            return entity;
        });

        var response = service.registrarMulta(emprestimo, 3, new BigDecimal("2.50"));

        assertThat(response).isNotNull();
        assertThat(response.diasAtraso()).isEqualTo(3);
        assertThat(response.valor()).isEqualByComparingTo("7.50");
        assertThat(response.status()).isEqualTo(StatusMulta.PENDENTE);
        assertThat(response.leitorNome()).isEqualTo("Ana");
        assertThat(response.livroTitulo()).isEqualTo("Clean Code");
    }

    @Test
    void registrarMultaIgnoraAtrasoZero() {
        var response = service.registrarMulta(emprestimo(), 0, new BigDecimal("2.50"));

        assertThat(response).isNull();
    }

    @Test
    void registrarMultaIgnoraDuplicidadeDoEmprestimo() {
        when(repository.existsByEmprestimoId(10L)).thenReturn(true);

        var response = service.registrarMulta(emprestimo(), 2, new BigDecimal("2.50"));

        assertThat(response).isNull();
    }

    private MultaModel multa(StatusMulta status) {
        MultaModel multa = new MultaModel();
        multa.setId(5L);
        multa.setEmprestimo(emprestimo());
        multa.setLeitor(emprestimo().getLeitor());
        multa.setDiasAtraso(2);
        multa.setValor(new BigDecimal("5.00"));
        multa.setStatus(status);
        return multa;
    }

    private EmprestimoModel emprestimo() {
        LeitorModel leitor = new LeitorModel();
        leitor.setId(2L);
        leitor.setNome("Ana");
        leitor.setEmail("ana@example.com");

        BibliotecaModel livro = new BibliotecaModel();
        livro.setId(1L);
        livro.setTitulo("Clean Code");

        EmprestimoModel emprestimo = new EmprestimoModel();
        emprestimo.setId(10L);
        emprestimo.setLivro(livro);
        emprestimo.setLeitor(leitor);
        return emprestimo;
    }
}
