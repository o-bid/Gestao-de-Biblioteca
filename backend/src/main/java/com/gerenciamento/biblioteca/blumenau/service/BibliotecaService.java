package com.gerenciamento.biblioteca.blumenau.service;

import com.gerenciamento.biblioteca.blumenau.dto.BibliotecaRequest;
import com.gerenciamento.biblioteca.blumenau.dto.BibliotecaResponse;
import com.gerenciamento.biblioteca.blumenau.exception.ConflictException;
import com.gerenciamento.biblioteca.blumenau.exception.ResourceNotFoundException;
import com.gerenciamento.biblioteca.blumenau.mapper.BibliotecaMapper;
import com.gerenciamento.biblioteca.blumenau.model.BibliotecaModel;
import com.gerenciamento.biblioteca.blumenau.repository.BibliotecaRepository;
import com.gerenciamento.biblioteca.blumenau.repository.EmprestimoRepository;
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
public class BibliotecaService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final Set<String> SORTABLE_PROPERTIES = Set.of(
            "id",
            "titulo",
            "autor",
            "isbn",
            "editora",
            "anoPublicacao",
            "categoria",
            "quantidadeTotal",
            "quantidadeDisponivel",
            "criadoEm",
            "atualizadoEm",
            "versao");

    private final BibliotecaRepository repository;
    private final EmprestimoRepository emprestimoRepository;

    public BibliotecaService(BibliotecaRepository repository, EmprestimoRepository emprestimoRepository) {
        this.repository = repository;
        this.emprestimoRepository = emprestimoRepository;
    }

    @Transactional(readOnly = true)
    public Page<BibliotecaResponse> listar(String q, String categoria, Pageable pageable) {
        String term = trimToNull(q);
        String category = trimToNull(categoria);
        String pattern = term == null ? null : "%" + term.toLowerCase(Locale.ROOT) + "%";

        Pageable safePageable = sanitizePageable(pageable);
        Page<BibliotecaModel> result = repository.findAll(
                (root, query, cb) -> {
                    List<Predicate> predicates = new ArrayList<>();

                    if (pattern != null) {
                        List<Predicate> alternatives = new ArrayList<>();
                        alternatives.add(cb.like(cb.lower(root.get("titulo")), pattern));
                        alternatives.add(cb.like(cb.lower(root.get("autor")), pattern));
                        alternatives.add(cb.like(cb.lower(root.get("isbn")), pattern));
                        alternatives.add(cb.like(cb.lower(root.get("editora")), pattern));
                        alternatives.add(cb.like(cb.lower(root.get("categoria")), pattern));
                        predicates.add(cb.or(alternatives.toArray(Predicate[]::new)));
                    }

                    if (category != null) {
                        predicates.add(cb.equal(
                                cb.lower(root.get("categoria")), category.toLowerCase(Locale.ROOT)));
                    }

                    return cb.and(predicates.toArray(Predicate[]::new));
                },
                safePageable);

        return result.map(BibliotecaMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public BibliotecaResponse buscar(Long id) {
        return BibliotecaMapper.toResponse(findEntity(id));
    }

    @Transactional
    public BibliotecaResponse criar(BibliotecaRequest request) {
        String isbn = normalizeIsbn(request.isbn());
        if (isbn != null && repository.existsByIsbn(isbn)) {
            throw new ConflictException("Já existe um livro com este ISBN.");
        }

        int quantidadeTotal = request.quantidadeTotal() == null ? -1 : request.quantidadeTotal();
        if (quantidadeTotal < 0) {
            throw new IllegalArgumentException("Quantidade total não pode ser negativa.");
        }

        BibliotecaModel entity = new BibliotecaModel();
        applyMetadata(entity, request, isbn);
        entity.setQuantidadeTotal(quantidadeTotal);
        entity.setQuantidadeDisponivel(quantidadeTotal);

        return BibliotecaMapper.toResponse(repository.save(entity));
    }

    @Transactional
    public BibliotecaResponse atualizar(Long id, BibliotecaRequest request) {
        BibliotecaModel entity = findEntity(id);
        String isbn = normalizeIsbn(request.isbn());
        if (isbn != null && repository.existsByIsbnAndIdNot(isbn, id)) {
            throw new ConflictException("Já existe outro livro com este ISBN.");
        }

        int quantidadeTotalNova = request.quantidadeTotal() == null ? -1 : request.quantidadeTotal();
        if (quantidadeTotalNova < 0) {
            throw new IllegalArgumentException("Quantidade total não pode ser negativa.");
        }

        int emprestados = entity.getQuantidadeTotal() - entity.getQuantidadeDisponivel();
        int quantidadeDisponivelNova = quantidadeTotalNova - emprestados;
        if (emprestados < 0 || quantidadeDisponivelNova < 0) {
            throw new ConflictException("Quantidade total não pode ser menor que o número de exemplares emprestados.");
        }

        applyMetadata(entity, request, isbn);
        entity.setQuantidadeTotal(quantidadeTotalNova);
        entity.setQuantidadeDisponivel(quantidadeDisponivelNova);

        return BibliotecaMapper.toResponse(repository.save(entity));
    }

    @Transactional
    public void remover(Long id) {
        BibliotecaModel entity = findEntity(id);
        if (emprestimoRepository.existsByLivroId(id)) {
            throw new ConflictException(
                    "Livro possui empréstimos registrados e não pode ser removido.");
        }
        repository.delete(entity);
    }

    private BibliotecaModel findEntity(Long id) {
        return repository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livro não encontrado com id " + id));
    }

    private void applyMetadata(BibliotecaModel entity, BibliotecaRequest request, String normalizedIsbn) {
        entity.setTitulo(request.titulo().trim());
        entity.setAutor(request.autor().trim());
        entity.setIsbn(normalizedIsbn);
        entity.setEditora(trimToNull(request.editora()));
        entity.setAnoPublicacao(request.anoPublicacao());
        entity.setCategoria(trimToNull(request.categoria()));
    }

    private Pageable sanitizePageable(Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            return PageRequest.of(0, DEFAULT_PAGE_SIZE, Sort.by(Sort.Order.asc("titulo")));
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

        Sort sort = safeOrders.isEmpty() ? Sort.by(Sort.Order.asc("titulo")) : Sort.by(safeOrders);
        return PageRequest.of(page, size, sort);
    }

    private static String normalizeIsbn(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        String normalized = trimmed.replaceAll("[\\s-]+", "").toUpperCase(Locale.ROOT);
        return normalized.isBlank() ? null : normalized;
    }

    private static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
