package com.gerenciamento.biblioteca.blumenau.config;

import com.gerenciamento.biblioteca.blumenau.model.RoleUsuario;
import com.gerenciamento.biblioteca.blumenau.model.UsuarioModel;
import com.gerenciamento.biblioteca.blumenau.repository.UsuarioRepository;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
public class AdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String senha;

    public AdminSeeder(
            UsuarioRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.password:}") String senha) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.senha = senha;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String emailNormalizado = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);

        if (emailNormalizado.isBlank() || senha == null || senha.isBlank()) {
            if (repository.count() == 0) {
                log.warn(
                        "Nenhum usuário cadastrado. Defina ADMIN_EMAIL e ADMIN_PASSWORD no .env"
                                + " para criar o primeiro administrador.");
            }
            return;
        }

        if (repository.existsByEmail(emailNormalizado)) {
            return;
        }

        UsuarioModel admin = new UsuarioModel();
        admin.setNome("Administrador");
        admin.setEmail(emailNormalizado);
        admin.setSenhaHash(passwordEncoder.encode(senha));
        admin.setRole(RoleUsuario.ADMIN);
        admin.setAtivo(true);
        repository.save(admin);

        log.info("Usuário administrador inicial criado: {}", emailNormalizado);
    }
}
