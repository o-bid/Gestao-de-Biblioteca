package com.gerenciamento.biblioteca.blumenau.service;

import com.gerenciamento.biblioteca.blumenau.dto.MultaResponse;
import com.gerenciamento.biblioteca.blumenau.exception.ConflictException;
import com.gerenciamento.biblioteca.blumenau.exception.ResourceNotFoundException;
import com.gerenciamento.biblioteca.blumenau.mapper.MultaMapper;
import com.gerenciamento.biblioteca.blumenau.model.BibliotecaModel;
import com.gerenciamento.biblioteca.blumenau.model.EmprestimoModel;
import com.gerenciamento.biblioteca.blumenau.model.LeitorModel;
import com.gerenciamento.biblioteca.blumenau.model.MultaModel;
import com.gerenciamento.biblioteca.blumenau.model.StatusMulta;
import com.gerenciamento.biblioteca.blumenau.repository.MultaRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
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
public class MultaService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final Set<String> SORTABLE_PROPERTIES = Set.of(
            "id",
            "diasAtraso",
            "valor",
            "status",
            "dataPagamento",
            "criadoEm",
            "atualizadoEm",
            "versao");

    private final MultaRepository repository;

    public MultaService(MultaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<MultaResponse> listar(String q, String status, Pageable pageable) {
        String term = trimToNull(q);
        String pattern = term == null ? null : "%" + term.toLowerCase(Locale.ROOT) + "%";
        StatusMulta statusFiltro = parseStatus(status);
        Pageable safePageable = sanitizePageable(pageable);

        Page<MultaModel> result = repository.findAll(
                (root, query, cb) -> {
                    List<Predicate> predicates = new ArrayList<>();

                    if (pattern != null) {
                        Join<MultaModel, LeitorModel> leitor = root.join("leitor", JoinType.INNER);
                        Join<MultaModel, EmprestimoModel> emprestimo =
                                root.join("emprestimo", JoinType.INNER);
                        Join<EmprestimoModel, BibliotecaModel> livro =
                                emprestimo.join("livro", JoinType.INNER);
                        predicates.add(cb.or(
                                cb.like(cb.lower(leitor.get("nome")), pattern),
                                cb.like(cb.lower(leitor.get("email")), pattern),
                                cb.like(cb.lower(livro.get("titulo")), pattern)));
                    }

                    if (statusFiltro != null) {
                        predicates.add(cb.equal(root.get("status"), statusFiltro));
                    }

                    return cb.and(predicates.toArray(Predicate[]::new));
                },
                safePageable);

        return result.map(MultaMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public MultaResponse buscar(Long id) {
        return MultaMapper.toResponse(findEntity(id));
    }

    @Transactional
    public MultaResponse pagar(Long id) {
        MultaModel entity = findEntity(id);
        if (entity.getStatus() == StatusMulta.PAGA || entity.getDataPagamento() != null) {
            throw new ConflictException("Esta multa já foi paga.");
        }

        entity.setStatus(StatusMulta.PAGA);
        entity.setDataPagamento(LocalDate.now());
        return MultaMapper.toResponse(repository.save(entity));
    }

    @Transactional
    public MultaResponse registrarMulta(
            EmprestimoModel emprestimo, long diasAtraso, BigDecimal valorDiaria) {
        if (emprestimo == null
                || emprestimo.getId() == null
                || diasAtraso <= 0
                || valorDiaria == null) {
            return null;
        }
        if (repository.existsByEmprestimoId(emprestimo.getId())) {
            return null;
        }

        MultaModel entity = new MultaModel();
        entity.setEmprestimo(emprestimo);
        entity.setLeitor(emprestimo.getLeitor());
        entity.setDiasAtraso((int) diasAtraso);
        entity.setValor(
                valorDiaria
                        .multiply(BigDecimal.valueOf(diasAtraso))
                        .setScale(2, RoundingMode.HALF_UP));
        entity.setStatus(StatusMulta.PENDENTE);

        return MultaMapper.toResponse(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public boolean existePendentePorLeitor(Long leitorId) {
        return leitorId != null
                && repository.existsByLeitorIdAndStatus(leitorId, StatusMulta.PENDENTE);
    }

    private MultaModel findEntity(Long id) {
        return repository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Multa não encontrada com id " + id));
    }

    private Pageable sanitizePageable(Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            return PageRequest.of(
                    0,
                    DEFAULT_PAGE_SIZE,
                    Sort.by(Sort.Order.desc("criadoEm"), Sort.Order.desc("id")));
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

        Sort sort = safeOrders.isEmpty()
                ? Sort.by(Sort.Order.desc("criadoEm"), Sort.Order.desc("id"))
                : Sort.by(safeOrders);
        return PageRequest.of(page, size, sort);
    }

    private static StatusMulta parseStatus(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        try {
            return StatusMulta.valueOf(trimmed.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Status inválido. Use PENDENTE ou PAGA.");
        }
    }

    private static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
