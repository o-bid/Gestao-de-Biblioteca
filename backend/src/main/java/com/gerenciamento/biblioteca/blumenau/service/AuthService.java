package com.gerenciamento.biblioteca.blumenau.service;

import com.gerenciamento.biblioteca.blumenau.dto.CadastroRequest;
import com.gerenciamento.biblioteca.blumenau.dto.LoginRequest;
import com.gerenciamento.biblioteca.blumenau.dto.LoginResponse;
import com.gerenciamento.biblioteca.blumenau.dto.UsuarioResponse;
import com.gerenciamento.biblioteca.blumenau.exception.ConflictException;
import com.gerenciamento.biblioteca.blumenau.exception.ResourceNotFoundException;
import com.gerenciamento.biblioteca.blumenau.mapper.UsuarioMapper;
import com.gerenciamento.biblioteca.blumenau.model.RoleUsuario;
import com.gerenciamento.biblioteca.blumenau.model.UsuarioModel;
import com.gerenciamento.biblioteca.blumenau.repository.UsuarioRepository;
import java.util.Locale;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository repository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        UsuarioModel usuario = repository
                .findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("E-mail ou senha inválidos."));

        if (!passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
            throw new BadCredentialsException("E-mail ou senha inválidos.");
        }
        if (!usuario.isAtivo()) {
            throw new DisabledException(
                    "Cadastro aguardando aprovação. Procure um administrador.");
        }

        JwtService.TokenGerado token = jwtService.gerar(usuario);
        return new LoginResponse(token.token(), token.expiraEm(), UsuarioMapper.toResponse(usuario));
    }

    @Transactional
    public UsuarioResponse cadastrar(CadastroRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (repository.existsByEmail(email)) {
            throw new ConflictException("Já existe um cadastro com este e-mail.");
        }

        UsuarioModel usuario = new UsuarioModel();
        usuario.setNome(request.nome().trim());
        usuario.setEmail(email);
        usuario.setSenhaHash(passwordEncoder.encode(request.senha()));
        usuario.setRole(RoleUsuario.BIBLIOTECARIO);
        usuario.setAtivo(false);

        return UsuarioMapper.toResponse(repository.save(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse me(String email) {
        return repository
                .findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .map(UsuarioMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário autenticado não encontrado."));
    }
}
