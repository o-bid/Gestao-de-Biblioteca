package com.gerenciamento.biblioteca.blumenau.controller;

import com.gerenciamento.biblioteca.blumenau.dto.CadastroRequest;
import com.gerenciamento.biblioteca.blumenau.dto.LoginRequest;
import com.gerenciamento.biblioteca.blumenau.dto.LoginResponse;
import com.gerenciamento.biblioteca.blumenau.dto.UsuarioResponse;
import com.gerenciamento.biblioteca.blumenau.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse cadastrar(@Valid @RequestBody CadastroRequest request) {
        return service.cadastrar(request);
    }

    @GetMapping("/me")
    public UsuarioResponse me(Authentication authentication) {
        return service.me(authentication.getName());
    }
}
