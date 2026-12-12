package com.gerenciamento.biblioteca.blumenau.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gerenciamento.biblioteca.blumenau.dto.LeitorRequest;
import com.gerenciamento.biblioteca.blumenau.exception.ConflictException;
import com.gerenciamento.biblioteca.blumenau.model.LeitorModel;
import com.gerenciamento.biblioteca.blumenau.repository.EmprestimoRepository;
import com.gerenciamento.biblioteca.blumenau.repository.LeitorRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LeitorServiceTest {

    @Mock
    private LeitorRepository repository;

    @Mock
    private EmprestimoRepository emprestimoRepository;

    private LeitorService service;

    @BeforeEach
    void setUp() {
        service = new LeitorService(repository, emprestimoRepository);
    }

    @Test
    void criarNormalizaEmailEDocumentoEAtivaPorPadrao() {
        when(repository.existsByEmail("ana@example.com")).thenReturn(false);
        when(repository.existsByDocumento("12345678900")).thenReturn(false);
        when(repository.save(any(LeitorModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.criar(
                new LeitorRequest(" Ana Silva ", " ANA@EXAMPLE.COM ", " (47) 99999-0000 ", "123.456.789-00", null));

        ArgumentCaptor<LeitorModel> captor = ArgumentCaptor.forClass(LeitorModel.class);
        verify(repository).save(captor.capture());
        LeitorModel saved = captor.getValue();
        assertThat(saved.getNome()).isEqualTo("Ana Silva");
        assertThat(saved.getEmail()).isEqualTo("ana@example.com");
        assertThat(saved.getDocumento()).isEqualTo("12345678900");
        assertThat(saved.isAtivo()).isTrue();
        assertThat(response.email()).isEqualTo("ana@example.com");
    }

    @Test
    void criarRejeitaEmailDuplicado() {
        when(repository.existsByEmail("ana@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(
                        new LeitorRequest("Ana", "ana@example.com", null, null, true)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("e-mail");
    }

    @Test
    void removerRejeitaLeitorComEmprestimos() {
        LeitorModel existing = new LeitorModel();
        existing.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(emprestimoRepository.existsByLeitorId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.remover(1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("empréstimos");

        verify(repository, never()).delete(any(LeitorModel.class));
    }
}
