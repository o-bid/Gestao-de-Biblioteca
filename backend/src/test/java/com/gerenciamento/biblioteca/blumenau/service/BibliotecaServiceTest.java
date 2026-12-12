package com.gerenciamento.biblioteca.blumenau.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gerenciamento.biblioteca.blumenau.dto.BibliotecaRequest;
import com.gerenciamento.biblioteca.blumenau.exception.ConflictException;
import com.gerenciamento.biblioteca.blumenau.model.BibliotecaModel;
import com.gerenciamento.biblioteca.blumenau.repository.BibliotecaRepository;
import com.gerenciamento.biblioteca.blumenau.repository.EmprestimoRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BibliotecaServiceTest {

    @Mock
    private BibliotecaRepository repository;

    @Mock
    private EmprestimoRepository emprestimoRepository;

    private BibliotecaService service;

    @BeforeEach
    void setUp() {
        service = new BibliotecaService(repository, emprestimoRepository);
    }

    @Test
    void criarDefineDisponibilidadeIgualAoTotalENormalizaIsbn() {
        when(repository.existsByIsbn("9788500000000")).thenReturn(false);
        when(repository.save(any(BibliotecaModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.criar(request(3, "978-8500 000000"));

        ArgumentCaptor<BibliotecaModel> captor = ArgumentCaptor.forClass(BibliotecaModel.class);
        verify(repository).save(captor.capture());
        BibliotecaModel saved = captor.getValue();
        assertThat(saved.getQuantidadeTotal()).isEqualTo(3);
        assertThat(saved.getQuantidadeDisponivel()).isEqualTo(3);
        assertThat(saved.getIsbn()).isEqualTo("9788500000000");
        assertThat(response.quantidadeTotal()).isEqualTo(3);
    }

    @Test
    void criarRejeitaIsbnDuplicado() {
        when(repository.existsByIsbn("9788500000000")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(request(1, "9788500000000")))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("ISBN");
    }

    @Test
    void atualizarPreservaExemplaresEmprestados() {
        BibliotecaModel existing = new BibliotecaModel();
        existing.setId(1L);
        existing.setTitulo("Livro antigo");
        existing.setAutor("Autora");
        existing.setQuantidadeTotal(5);
        existing.setQuantidadeDisponivel(2); // 3 exemplares emprestados
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(BibliotecaModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.atualizar(1L, request(4, null));

        ArgumentCaptor<BibliotecaModel> captor = ArgumentCaptor.forClass(BibliotecaModel.class);
        verify(repository).save(captor.capture());
        BibliotecaModel saved = captor.getValue();
        assertThat(saved.getQuantidadeTotal()).isEqualTo(4);
        assertThat(saved.getQuantidadeDisponivel()).isEqualTo(1);
    }

    @Test
    void atualizarRejeitaTotalMenorQueEmprestados() {
        BibliotecaModel existing = new BibliotecaModel();
        existing.setId(1L);
        existing.setTitulo("Livro antigo");
        existing.setAutor("Autora");
        existing.setQuantidadeTotal(5);
        existing.setQuantidadeDisponivel(2);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.atualizar(1L, request(2, null)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("emprestados");
    }

    @Test
    void removerRejeitaLivroComEmprestimosRegistrados() {
        BibliotecaModel existing = new BibliotecaModel();
        existing.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(emprestimoRepository.existsByLivroId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.remover(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("empréstimos");
    }

    private BibliotecaRequest request(int quantidadeTotal, String isbn) {
        return new BibliotecaRequest(
                "Clean Code",
                "Robert C. Martin",
                isbn,
                "Prentice Hall",
                2008,
                "Tecnologia",
                quantidadeTotal);
    }
}
