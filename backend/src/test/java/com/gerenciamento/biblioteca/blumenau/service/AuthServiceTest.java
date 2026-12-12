package com.gerenciamento.biblioteca.blumenau.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.gerenciamento.biblioteca.blumenau.dto.CadastroRequest;
import com.gerenciamento.biblioteca.blumenau.dto.LoginRequest;
import com.gerenciamento.biblioteca.blumenau.exception.ConflictException;
import com.gerenciamento.biblioteca.blumenau.model.RoleUsuario;
import com.gerenciamento.biblioteca.blumenau.model.UsuarioModel;
import com.gerenciamento.biblioteca.blumenau.repository.UsuarioRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(repository, passwordEncoder, jwtService);
    }

    @Test
    void cadastrarCriaBibliotecarioInativo() {
        when(repository.existsByEmail("novo@example.com")).thenReturn(false);
        when(passwordEncoder.encode("senha-segura")).thenReturn("hash");
        when(repository.save(any(UsuarioModel.class))).thenAnswer(i -> {
            UsuarioModel entity = i.getArgument(0);
            entity.setId(7L);
            return entity;
        });

        var response = service.cadastrar(
                new CadastroRequest(" Novo Usuário ", "NOVO@Example.com", "senha-segura"));

        assertThat(response.id()).isEqualTo(7L);
        assertThat(response.email()).isEqualTo("novo@example.com");
        assertThat(response.role()).isEqualTo(RoleUsuario.BIBLIOTECARIO);
        assertThat(response.ativo()).isFalse();
    }

    @Test
    void cadastrarRejeitaEmailDuplicado() {
        when(repository.existsByEmail("novo@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar(
                        new CadastroRequest("Novo", "novo@example.com", "senha-segura")))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("e-mail");
    }

    @Test
    void loginRejeitaUsuarioInativoMesmoComSenhaCorreta() {
        UsuarioModel inativo = usuario(false);
        when(repository.findByEmail("novo@example.com")).thenReturn(Optional.of(inativo));
        when(passwordEncoder.matches("senha-segura", "hash")).thenReturn(true);

        assertThatThrownBy(() -> service.login(
                        new LoginRequest("novo@example.com", "senha-segura")))
                .isInstanceOf(DisabledException.class)
                .hasMessageContaining("aprovação");
    }

    @Test
    void loginRejeitaSenhaIncorreta() {
        when(repository.findByEmail("novo@example.com"))
                .thenReturn(Optional.of(usuario(true)));
        when(passwordEncoder.matches("errada", "hash")).thenReturn(false);

        assertThatThrownBy(() -> service.login(new LoginRequest("novo@example.com", "errada")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void loginDeUsuarioAtivoRetornaToken() {
        when(repository.findByEmail("novo@example.com"))
                .thenReturn(Optional.of(usuario(true)));
        when(passwordEncoder.matches("senha-segura", "hash")).thenReturn(true);
        when(jwtService.gerar(any(UsuarioModel.class)))
                .thenReturn(new JwtService.TokenGerado("token-jwt", Instant.now().plusSeconds(600)));

        var response = service.login(new LoginRequest("novo@example.com", "senha-segura"));

        assertThat(response.token()).isEqualTo("token-jwt");
        assertThat(response.usuario().email()).isEqualTo("novo@example.com");
    }

    private UsuarioModel usuario(boolean ativo) {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setId(7L);
        usuario.setNome("Novo Usuário");
        usuario.setEmail("novo@example.com");
        usuario.setSenhaHash("hash");
        usuario.setRole(RoleUsuario.BIBLIOTECARIO);
        usuario.setAtivo(ativo);
        return usuario;
    }
}
