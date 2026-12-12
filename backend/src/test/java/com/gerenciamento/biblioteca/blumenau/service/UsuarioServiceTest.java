package com.gerenciamento.biblioteca.blumenau.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gerenciamento.biblioteca.blumenau.dto.UsuarioRequest;
import com.gerenciamento.biblioteca.blumenau.exception.ConflictException;
import com.gerenciamento.biblioteca.blumenau.model.RoleUsuario;
import com.gerenciamento.biblioteca.blumenau.model.UsuarioModel;
import com.gerenciamento.biblioteca.blumenau.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);
    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = new UsuarioService(repository, passwordEncoder);
    }

    @Test
    void criarNormalizaEmailEGeraHashDaSenha() {
        when(repository.existsByEmail("maria@example.com")).thenReturn(false);
        when(repository.save(any(UsuarioModel.class))).thenAnswer(i -> {
            UsuarioModel entity = i.getArgument(0);
            entity.setId(3L);
            return entity;
        });

        var response = service.criar(new UsuarioRequest(
                " Maria ", "MARIA@Example.com ", "senha-segura", null, null));

        assertThat(response.id()).isEqualTo(3L);
        assertThat(response.email()).isEqualTo("maria@example.com");
        assertThat(response.role()).isEqualTo(RoleUsuario.BIBLIOTECARIO);
        assertThat(response.ativo()).isTrue();
    }

    @Test
    void criarRejeitaEmailDuplicado() {
        when(repository.existsByEmail("maria@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.criar(new UsuarioRequest(
                        "Maria", "maria@example.com", "senha-segura", null, null)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("e-mail");
    }

    @Test
    void criarExigeSenha() {
        when(repository.existsByEmail("maria@example.com")).thenReturn(false);

        assertThatThrownBy(() -> service.criar(new UsuarioRequest(
                        "Maria", "maria@example.com", "  ", null, null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Senha");
    }

    @Test
    void atualizarNaoAlteraSenhaQuandoVazia() {
        UsuarioModel admin = usuario(1L, RoleUsuario.ADMIN, true);
        String hashOriginal = admin.getSenhaHash();
        when(repository.findById(1L)).thenReturn(Optional.of(admin));
        when(repository.existsByEmailAndIdNot("admin@example.com", 1L)).thenReturn(false);
        when(repository.save(any(UsuarioModel.class))).thenAnswer(i -> i.getArgument(0));

        service.atualizar(1L, new UsuarioRequest(
                "Admin", "admin@example.com", "  ", RoleUsuario.ADMIN, true));

        assertThat(admin.getSenhaHash()).isEqualTo(hashOriginal);
    }

    @Test
    void atualizarRejeitaRemoverUltimoAdminAtivo() {
        UsuarioModel admin = usuario(1L, RoleUsuario.ADMIN, true);
        when(repository.findById(1L)).thenReturn(Optional.of(admin));
        when(repository.existsByEmailAndIdNot(anyString(), any())).thenReturn(false);
        when(repository.countByRoleAndAtivoTrue(RoleUsuario.ADMIN)).thenReturn(1L);

        assertThatThrownBy(() -> service.atualizar(1L, new UsuarioRequest(
                        "Admin", "admin@example.com", null, RoleUsuario.BIBLIOTECARIO, true)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("administrador");

        verify(repository, never()).save(any(UsuarioModel.class));
    }

    @Test
    void definirAtivoAprovaCadastroPendente() {
        UsuarioModel pendente = usuario(2L, RoleUsuario.BIBLIOTECARIO, false);
        when(repository.findById(2L)).thenReturn(Optional.of(pendente));
        when(repository.save(any(UsuarioModel.class))).thenAnswer(i -> i.getArgument(0));

        var response = service.definirAtivo(2L, true);

        assertThat(response.ativo()).isTrue();
        assertThat(pendente.isAtivo()).isTrue();
    }

    @Test
    void definirAtivoRejeitaDesativarUltimoAdminAtivo() {
        UsuarioModel admin = usuario(1L, RoleUsuario.ADMIN, true);
        when(repository.findById(1L)).thenReturn(Optional.of(admin));
        when(repository.countByRoleAndAtivoTrue(RoleUsuario.ADMIN)).thenReturn(1L);

        assertThatThrownBy(() -> service.definirAtivo(1L, false))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("administrador");

        verify(repository, never()).save(any(UsuarioModel.class));
    }

    private UsuarioModel usuario(Long id, RoleUsuario role, boolean ativo) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setId(id);
        usuario.setNome("Admin");
        usuario.setEmail("admin@example.com");
        usuario.setSenhaHash(passwordEncoder.encode("senha-antiga"));
        usuario.setRole(role);
        usuario.setAtivo(ativo);
        return usuario;
    }
}
