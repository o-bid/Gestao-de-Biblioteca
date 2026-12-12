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

    public BibliotecaService(
            BibliotecaRepository repository, EmprestimoRepository emprestimoRepository) {
        this.repository = repository;
        this.emprestimoRepository = emprestimoRepository;
    }

    @Transactional(readOnly = true)
    public Page<BibliotecaResponse> listar(Pageable pageable, String q, String categoria) {
        String term = trimToNull(q);
        String categoriaFiltro = trimToNull(categoria);
        String pattern = term == null ? null : "%" + term.toLowerCase(Locale.ROOT) + "%";
        Pageable safePageable = sanitizePageable(pageable);

        Page<BibliotecaModel> result = repository.findAll(
                (root, query, cb) -> {
                    List<Predicate> predicates = new ArrayList<>();

                    if (pattern != null) {
                        predicates.add(cb.or(
                                cb.like(cb.lower(root.get("titulo")), pattern),
                                cb.like(cb.lower(root.get("autor")), pattern),
                                cb.like(cb.lower(root.get("isbn")), pattern),
                                cb.like(cb.lower(root.get("categoria")), pattern)));
                    }

                    if (categoriaFiltro != null) {
                        predicates.add(cb.equal(
                                cb.lower(root.get("categoria")),
                                categoriaFiltro.toLowerCase(Locale.ROOT)));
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
            throw new ConflictException("Já existe um livro com o ISBN informado.");
        }

        BibliotecaModel entity = new BibliotecaModel();
        applyRequest(entity, request, isbn);
        entity.setQuantidadeDisponivel(entity.getQuantidadeTotal());

        return BibliotecaMapper.toResponse(repository.save(entity));
    }

    @Transactional
    public BibliotecaResponse atualizar(Long id, BibliotecaRequest request) {
        BibliotecaModel entity = findEntity(id);

        int totalAtual = entity.getQuantidadeTotal();
        int disponivelAtual = entity.getQuantidadeDisponivel();
        int emprestados = Math.max(0, totalAtual - disponivelAtual);
        int novoTotal = request.quantidadeTotal() == null ? totalAtual : request.quantidadeTotal();

        if (novoTotal < emprestados) {
            throw new ConflictException(
                    "Não é possível reduzir o total abaixo dos exemplares emprestados ("
                            + emprestados
                            + ").");
        }

        String isbn = normalizeIsbn(request.isbn());
        if (isbn != null && !isbn.equals(entity.getIsbn()) && repository.existsByIsbn(isbn)) {
            throw new ConflictException("Já existe um livro com o ISBN informado.");
        }

        applyRequest(entity, request, isbn);
        entity.setQuantidadeDisponivel(novoTotal - emprestados);

        return BibliotecaMapper.toResponse(repository.save(entity));
    }

    @Transactional
    public void remover(Long id) {
        BibliotecaModel entity = findEntity(id);
        if (emprestimoRepository.existsByLivroId(id)) {
            throw new ConflictException(
                    "Não é possível remover um livro com empréstimos registrados.");
        }
        repository.delete(entity);
    }

    private BibliotecaModel findEntity(Long id) {
        return repository
                .findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Livro não encontrado com id " + id));
    }

    private void applyRequest(BibliotecaModel entity, BibliotecaRequest request, String isbn) {
        entity.setTitulo(request.titulo().trim());
        entity.setAutor(request.autor().trim());
        entity.setIsbn(isbn);
        entity.setEditora(trimToNull(request.editora()));
        entity.setAnoPublicacao(request.anoPublicacao());
        entity.setCategoria(trimToNull(request.categoria()));
        entity.setQuantidadeTotal(
                request.quantidadeTotal() == null ? entity.getQuantidadeTotal() : request.quantidadeTotal());
    }

    private Pageable sanitizePageable(Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            return PageRequest.of(0, DEFAULT_PAGE_SIZE, Sort.by("titulo").ascending());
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

        Sort sort = safeOrders.isEmpty() ? Sort.by("titulo").ascending() : Sort.by(safeOrders);
        return PageRequest.of(page, size, sort);
    }

    private static String normalizeIsbn(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        String digits = trimmed.replaceAll("[^0-9Xx]", "").toUpperCase(Locale.ROOT);
        return digits.isBlank() ? null : digits;
    }

    private static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
