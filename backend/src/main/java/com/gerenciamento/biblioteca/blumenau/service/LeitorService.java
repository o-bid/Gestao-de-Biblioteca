package com.gerenciamento.biblioteca.blumenau.service;

import com.gerenciamento.biblioteca.blumenau.dto.LeitorRequest;
import com.gerenciamento.biblioteca.blumenau.dto.LeitorResponse;
import com.gerenciamento.biblioteca.blumenau.exception.ConflictException;
import com.gerenciamento.biblioteca.blumenau.exception.ResourceNotFoundException;
import com.gerenciamento.biblioteca.blumenau.mapper.LeitorMapper;
import com.gerenciamento.biblioteca.blumenau.model.LeitorModel;
import com.gerenciamento.biblioteca.blumenau.repository.EmprestimoRepository;
import com.gerenciamento.biblioteca.blumenau.repository.LeitorRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeitorService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final Set<String> SORTABLE_PROPERTIES = Set.of(
            "id",
            "nome",
            "email",
            "telefone",
            "documento",
            "ativo",
            "criadoEm",
            "atualizadoEm",
            "versao");

    private final LeitorRepository repository;
    private final EmprestimoRepository emprestimoRepository;

    public LeitorService(LeitorRepository repository, EmprestimoRepository emprestimoRepository) {
        this.repository = repository;
        this.emprestimoRepository = emprestimoRepository;
    }

    @Transactional(readOnly = true)
    public Page<LeitorResponse> listar(String q, Boolean ativo, Pageable pageable) {
        String term = trimToNull(q);
        String pattern = term == null ? null : "%" + term.toLowerCase(Locale.ROOT) + "%";
        Pageable safePageable = sanitizePageable(pageable);

        Page<LeitorModel> result = repository.findAll(
                (root, query, cb) -> {
                    List<Predicate> predicates = new ArrayList<>();

                    if (pattern != null) {
                        predicates.add(cb.or(
                                cb.like(cb.lower(root.get("nome")), pattern),
                                cb.like(cb.lower(root.get("email")), pattern),
                                cb.like(cb.lower(root.get("telefone")), pattern),
                                cb.like(cb.lower(root.get("documento")), pattern)));
                    }

                    if (ativo != null) {
                        predicates.add(cb.equal(root.get("ativo"), ativo));
                    }

                    return cb.and(predicates.toArray(Predicate[]::new));
                },
                safePageable);

        return result.map(LeitorMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public LeitorResponse buscar(Long id) {
        return LeitorMapper.toResponse(findEntity(id));
    }

    @Transactional
    public LeitorResponse criar(LeitorRequest request) {
        String email = normalizeEmail(request.email());
        String documento = normalizeDocumento(request.documento());

        if (repository.existsByEmail(email)) {
            throw new ConflictException("Já existe um leitor com este e-mail.");
        }
        if (documento != null && repository.existsByDocumento(documento)) {
            throw new ConflictException("Já existe um leitor com este documento.");
        }

        LeitorModel entity = new LeitorModel();
        apply(entity, request, email, documento);
        entity.setAtivo(request.ativo() == null || request.ativo());

        return LeitorMapper.toResponse(repository.save(entity));
    }

    @Transactional
    public LeitorResponse atualizar(Long id, LeitorRequest request) {
        LeitorModel entity = findEntity(id);
        String email = normalizeEmail(request.email());
        String documento = normalizeDocumento(request.documento());

        if (repository.existsByEmailAndIdNot(email, id)) {
            throw new ConflictException("Já existe outro leitor com este e-mail.");
        }
        if (documento != null && repository.existsByDocumentoAndIdNot(documento, id)) {
            throw new ConflictException("Já existe outro leitor com este documento.");
        }

        apply(entity, request, email, documento);
        if (request.ativo() != null) {
            entity.setAtivo(request.ativo());
        }

        return LeitorMapper.toResponse(repository.save(entity));
    }

    @Transactional
    public void remover(Long id) {
        LeitorModel entity = findEntity(id);
        if (emprestimoRepository.existsByLeitorId(id)) {
            throw new ConflictException(
                    "Leitor possui empréstimos registrados e não pode ser removido. Desative-o em vez de removê-lo.");
        }
        repository.delete(entity);
    }

    private LeitorModel findEntity(Long id) {
        return repository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leitor não encontrado com id " + id));
    }

    private void apply(LeitorModel entity, LeitorRequest request, String normalizedEmail, String normalizedDocumento) {
        entity.setNome(request.nome().trim());
        entity.setEmail(normalizedEmail);
        entity.setTelefone(trimToNull(request.telefone()));
        entity.setDocumento(normalizedDocumento);
    }

    private Pageable sanitizePageable(Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            return PageRequest.of(0, DEFAULT_PAGE_SIZE, Sort.by(Sort.Order.asc("nome")));
        }

        int page = Math.max(0, pageable.getPageNumber());
        int size = Math.min(MAX_PAGE_SIZE, Math.max(1, pageable.getPageSize()));
        List<Sort.Order> safeOrders = new ArrayList<>();

        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE_PROPERTIES.contains(order.getProperty())) {
                continue;
            }
            Sort.Order safeOrder = new Sort.Order(order.getDirection(), order.getProperty());
            if (order.isIgnoreCase()) {
                safeOrder = safeOrder.ignoreCase();
            }
            safeOrders.add(safeOrder);
        }

        Sort sort = safeOrders.isEmpty() ? Sort.by(Sort.Order.asc("nome")) : Sort.by(safeOrders);
        return PageRequest.of(page, size, sort);
    }

    private static String normalizeEmail(String value) {
        String trimmed = trimToNull(value);
        return trimmed == null ? null : trimmed.toLowerCase(Locale.ROOT);
    }

    private static String normalizeDocumento(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        String normalized = trimmed.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
        return normalized.isBlank() ? null : normalized;
    }

    private static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
