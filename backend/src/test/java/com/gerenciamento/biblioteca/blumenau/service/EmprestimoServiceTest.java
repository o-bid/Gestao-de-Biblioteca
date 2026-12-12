package com.gerenciamento.biblioteca.blumenau.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.gerenciamento.biblioteca.blumenau.dto.EmprestimoRequest;
import com.gerenciamento.biblioteca.blumenau.exception.ConflictException;
import com.gerenciamento.biblioteca.blumenau.model.BibliotecaModel;
import com.gerenciamento.biblioteca.blumenau.model.EmprestimoModel;
import com.gerenciamento.biblioteca.blumenau.model.LeitorModel;
import com.gerenciamento.biblioteca.blumenau.model.StatusEmprestimo;
import com.gerenciamento.biblioteca.blumenau.repository.BibliotecaRepository;
import com.gerenciamento.biblioteca.blumenau.repository.EmprestimoRepository;
import com.gerenciamento.biblioteca.blumenau.repository.LeitorRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmprestimoServiceTest {

    @Mock
    private EmprestimoRepository repository;

    @Mock
    private BibliotecaRepository bibliotecaRepository;

    @Mock
    private LeitorRepository leitorRepository;

    @Mock
    private MultaService multaService;

    private EmprestimoService service;

    @BeforeEach
    void setUp() {
        service = new EmprestimoService(
                repository,
                bibliotecaRepository,
                leitorRepository,
                multaService,
                new BigDecimal("2.00"));
    }

    @Test
    void criarBaixaDisponibilidadeECriaEmprestimoAtivo() {
        BibliotecaModel livro = livro(3, 3);
        LeitorModel leitor = leitor(true);
        when(bibliotecaRepository.findById(1L)).thenReturn(Optional.of(livro));
        when(leitorRepository.findById(2L)).thenReturn(Optional.of(leitor));
        when(repository.existsByLeitorIdAndLivroIdAndStatus(2L, 1L, StatusEmprestimo.ATIVO))
                .thenReturn(false);
        when(bibliotecaRepository.save(any(BibliotecaModel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(repository.save(any(EmprestimoModel.class))).thenAnswer(invocation -> {
            EmprestimoModel entity = invocation.getArgument(0);
            entity.setId(10L);
            return entity;
        });

        LocalDate hoje = LocalDate.now();
        var response = service.criar(new EmprestimoRequest(1L, 2L, hoje, hoje.plusDays(7)));

        assertThat(livro.getQuantidadeDisponivel()).isEqualTo(2);
        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.status()).isEqualTo(StatusEmprestimo.ATIVO);
        assertThat(response.livroTitulo()).isEqualTo("Clean Code");
        assertThat(response.leitorNome()).isEqualTo("Ana");
        assertThat(response.atrasado()).isFalse();
    }

    @Test
    void criarRejeitaLivroSemDisponibilidade() {
        when(bibliotecaRepository.findById(1L)).thenReturn(Optional.of(livro(2, 0)));
        when(leitorRepository.findById(2L)).thenReturn(Optional.of(leitor(true)));

        assertThatThrownBy(() -> service.criar(requestInvalido()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("disponíveis");
    }

    @Test
    void criarRejeitaLeitorInativo() {
        when(bibliotecaRepository.findById(1L)).thenReturn(Optional.of(livro(2, 2)));
        when(leitorRepository.findById(2L)).thenReturn(Optional.of(leitor(false)));

        assertThatThrownBy(() -> service.criar(requestInvalido()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("inativo");
    }

    @Test
    void criarRejeitaEmprestimoDuplicadoAtivo() {
        when(bibliotecaRepository.findById(1L)).thenReturn(Optional.of(livro(2, 2)));
        when(leitorRepository.findById(2L)).thenReturn(Optional.of(leitor(true)));
        when(repository.existsByLeitorIdAndLivroIdAndStatus(2L, 1L, StatusEmprestimo.ATIVO))
                .thenReturn(true);

        assertThatThrownBy(() -> service.criar(requestInvalido()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("já possui");
    }

    @Test
    void criarRejeitaDataPrevistaAnteriorAoEmprestimo() {
        when(bibliotecaRepository.findById(1L)).thenReturn(Optional.of(livro(2, 2)));
        when(leitorRepository.findById(2L)).thenReturn(Optional.of(leitor(true)));
        when(repository.existsByLeitorIdAndLivroIdAndStatus(2L, 1L, StatusEmprestimo.ATIVO))
                .thenReturn(false);

        LocalDate hoje = LocalDate.now();
        assertThatThrownBy(() -> service.criar(new EmprestimoRequest(1L, 2L, hoje, hoje.minusDays(1))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("anterior");
    }

    @Test
    void devolverAtualizaStatusEDisponibilidade() {
        BibliotecaModel livro = livro(3, 2);
        EmprestimoModel emprestimo = new EmprestimoModel();
        emprestimo.setId(10L);
        emprestimo.setLivro(livro);
        emprestimo.setLeitor(leitor(true));
        emprestimo.setDataEmprestimo(LocalDate.now().minusDays(3));
        emprestimo.setDataPrevistaDevolucao(LocalDate.now().plusDays(4));
        emprestimo.setStatus(StatusEmprestimo.ATIVO);

        when(repository.findById(10L)).thenReturn(Optional.of(emprestimo));
        when(bibliotecaRepository.save(any(BibliotecaModel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(repository.save(any(EmprestimoModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.devolver(10L);

        assertThat(response.status()).isEqualTo(StatusEmprestimo.DEVOLVIDO);
        assertThat(response.dataDevolucao()).isEqualTo(LocalDate.now());
        assertThat(livro.getQuantidadeDisponivel()).isEqualTo(3);
    }

    @Test
    void devolverRejeitaEmprestimoJaDevolvido() {
        EmprestimoModel emprestimo = new EmprestimoModel();
        emprestimo.setId(10L);
        emprestimo.setLivro(livro(3, 3));
        emprestimo.setLeitor(leitor(true));
        emprestimo.setDataEmprestimo(LocalDate.now().minusDays(5));
        emprestimo.setDataPrevistaDevolucao(LocalDate.now().minusDays(1));
        emprestimo.setDataDevolucao(LocalDate.now().minusDays(1));
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        when(repository.findById(10L)).thenReturn(Optional.of(emprestimo));

        assertThatThrownBy(() -> service.devolver(10L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("já foi devolvido");
    }

    private EmprestimoRequest requestInvalido() {
        LocalDate hoje = LocalDate.now();
        return new EmprestimoRequest(1L, 2L, hoje, hoje.plusDays(7));
    }

    private BibliotecaModel livro(int total, int disponivel) {
        BibliotecaModel livro = new BibliotecaModel();
        livro.setId(1L);
        livro.setTitulo("Clean Code");
        livro.setAutor("Robert C. Martin");
        livro.setQuantidadeTotal(total);
        livro.setQuantidadeDisponivel(disponivel);
        return livro;
    }

    private LeitorModel leitor(boolean ativo) {
        LeitorModel leitor = new LeitorModel();
        leitor.setId(2L);
        leitor.setNome("Ana");
        leitor.setEmail("ana@example.com");
        leitor.setAtivo(ativo);
        return leitor;
    }
}
