package com.gerenciamento.biblioteca.blumenau.service;

import com.gerenciamento.biblioteca.blumenau.dto.UsuarioRequest;
import com.gerenciamento.biblioteca.blumenau.dto.UsuarioResponse;
import com.gerenciamento.biblioteca.blumenau.exception.ConflictException;
import com.gerenciamento.biblioteca.blumenau.exception.ResourceNotFoundException;
import com.gerenciamento.biblioteca.blumenau.mapper.UsuarioMapper;
import com.gerenciamento.biblioteca.blumenau.model.RoleUsuario;
import com.gerenciamento.biblioteca.blumenau.model.UsuarioModel;
import com.gerenciamento.biblioteca.blumenau.repository.UsuarioRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final Set<String> SORTABLE_PROPERTIES = Set.of(
            "id", "nome", "email", "role", "ativo", "criadoEm", "atualizadoEm", "versao");

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listar(
            String q, String role, Boolean ativo, Pageable pageable) {
        String term = trimToNull(q);
        String pattern = term == null ? null : "%" + term.toLowerCase(Locale.ROOT) + "%";
        RoleUsuario roleFiltro = parseRole(role);
        Pageable safePageable = sanitizePageable(pageable);

        Page<UsuarioModel> result = repository.findAll(
                (root, query, cb) -> {
                    List<Predicate> predicates = new ArrayList<>();

                    if (pattern != null) {
                        predicates.add(cb.or(
                                cb.like(cb.lower(root.get("nome")), pattern),
                                cb.like(cb.lower(root.get("email")), pattern)));
                    }
                    if (roleFiltro != null) {
                        predicates.add(cb.equal(root.get("role"), roleFiltro));
                    }
                    if (ativo != null) {
                        predicates.add(cb.equal(root.get("ativo"), ativo));
                    }

                    return cb.and(predicates.toArray(Predicate[]::new));
                },
                safePageable);

        return result.map(UsuarioMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return UsuarioMapper.toResponse(findEntity(id));
    }

    @Transactional
    public UsuarioResponse criar(UsuarioRequest request) {
        String email = normalizeEmail(request.email());
        if (repository.existsByEmail(email)) {
            throw new ConflictException("Já existe um usuário com este e-mail.");
        }
        if (request.senha() == null || request.senha().isBlank()) {
            throw new IllegalArgumentException("Senha é obrigatória para criar um usuário.");
        }

        UsuarioModel entity = new UsuarioModel();
        entity.setNome(request.nome().trim());
        entity.setEmail(email);
        entity.setSenhaHash(passwordEncoder.encode(request.senha()));
        entity.setRole(request.role() == null ? RoleUsuario.BIBLIOTECARIO : request.role());
        entity.setAtivo(request.ativo() == null || request.ativo());

        return UsuarioMapper.toResponse(repository.save(entity));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioRequest request) {
        UsuarioModel entity = findEntity(id);
        String email = normalizeEmail(request.email());

        if (repository.existsByEmailAndIdNot(email, id)) {
            throw new ConflictException("Já existe outro usuário com este e-mail.");
        }

        RoleUsuario novoRole = request.role() == null ? entity.getRole() : request.role();
        boolean novoAtivo = request.ativo() == null ? entity.isAtivo() : request.ativo();

        if (entity.getRole() == RoleUsuario.ADMIN
                && entity.isAtivo()
                && (novoRole != RoleUsuario.ADMIN || !novoAtivo)
                && repository.countByRoleAndAtivoTrue(RoleUsuario.ADMIN) <= 1) {
            throw new ConflictException(
                    "Não é possível desativar ou remover o último administrador ativo.");
        }

        entity.setNome(request.nome().trim());
        entity.setEmail(email);
        entity.setRole(novoRole);
        entity.setAtivo(novoAtivo);
        if (request.senha() != null && !request.senha().isBlank()) {
            entity.setSenhaHash(passwordEncoder.encode(request.senha()));
        }

        return UsuarioMapper.toResponse(repository.save(entity));
    }

    @Transactional
    public UsuarioResponse definirAtivo(Long id, boolean ativo) {
        UsuarioModel entity = findEntity(id);
        if (!ativo
                && entity.isAtivo()
                && entity.getRole() == RoleUsuario.ADMIN
                && repository.countByRoleAndAtivoTrue(RoleUsuario.ADMIN) <= 1) {
            throw new ConflictException(
                    "Não é possível desativar o último administrador ativo.");
        }
        entity.setAtivo(ativo);
        return UsuarioMapper.toResponse(repository.save(entity));
    }

    @Transactional
    public void remover(Long id) {
        UsuarioModel entity = findEntity(id);
        if (entity.getRole() == RoleUsuario.ADMIN
                && entity.isAtivo()
                && repository.countByRoleAndAtivoTrue(RoleUsuario.ADMIN) <= 1) {
            throw new ConflictException("Não é possível remover o último administrador ativo.");
        }
        repository.delete(entity);
    }

    private UsuarioModel findEntity(Long id) {
        return repository
                .findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Usuário não encontrado com id " + id));
    }

    private Pageable sanitizePageable(Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            return PageRequest.of(0, DEFAULT_PAGE_SIZE, Sort.by("nome").ascending());
        }

        int page = Math.max(0, pageable.getPageNumber());
        int size = Math.min(MAX_PAGE_SIZE, Math.max(1, pageable.getPageSize()));
        List<Sort.Order> safeOrders = new ArrayList<>();

        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE_PROPERTIES.contains(order.getProperty())) {
                continue;
            }
            safeOrders.add(new Sort.Order(order.getDirection(), order.getProperty()));
        }

        Sort sort = safeOrders.isEmpty() ? Sort.by("nome").ascending() : Sort.by(safeOrders);
        return PageRequest.of(page, size, sort);
    }

    private static RoleUsuario parseRole(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        try {
            return RoleUsuario.valueOf(trimmed.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Perfil inválido. Use ADMIN ou BIBLIOTECARIO.");
        }
    }

    private static String normalizeEmail(String value) {
        String trimmed = trimToNull(value);
        return trimmed == null ? null : trimmed.toLowerCase(Locale.ROOT);
    }

    private static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
