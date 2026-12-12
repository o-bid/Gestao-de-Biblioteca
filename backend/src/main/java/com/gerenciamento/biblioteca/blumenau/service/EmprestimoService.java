package com.gerenciamento.biblioteca.blumenau.service;

import com.gerenciamento.biblioteca.blumenau.dto.EmprestimoRequest;
import com.gerenciamento.biblioteca.blumenau.dto.EmprestimoResponse;
import com.gerenciamento.biblioteca.blumenau.exception.ConflictException;
import com.gerenciamento.biblioteca.blumenau.exception.ResourceNotFoundException;
import com.gerenciamento.biblioteca.blumenau.mapper.EmprestimoMapper;
import com.gerenciamento.biblioteca.blumenau.model.BibliotecaModel;
import com.gerenciamento.biblioteca.blumenau.model.EmprestimoModel;
import com.gerenciamento.biblioteca.blumenau.model.LeitorModel;
import com.gerenciamento.biblioteca.blumenau.model.StatusEmprestimo;
import com.gerenciamento.biblioteca.blumenau.repository.BibliotecaRepository;
import com.gerenciamento.biblioteca.blumenau.repository.EmprestimoRepository;
import com.gerenciamento.biblioteca.blumenau.repository.LeitorRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmprestimoService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final Set<String> SORTABLE_PROPERTIES = Set.of(
            "id",
            "dataEmprestimo",
            "dataPrevistaDevolucao",
            "dataDevolucao",
            "status",
            "criadoEm",
            "atualizadoEm",
            "versao");

    private final EmprestimoRepository repository;
    private final BibliotecaRepository bibliotecaRepository;
    private final LeitorRepository leitorRepository;
    private final MultaService multaService;
    private final BigDecimal valorDiariaMulta;

    public EmprestimoService(
            EmprestimoRepository repository,
            BibliotecaRepository bibliotecaRepository,
            LeitorRepository leitorRepository,
            MultaService multaService,
            @Value("${app.multa.valor-diaria:2.00}") BigDecimal valorDiariaMulta) {
        this.repository = repository;
        this.bibliotecaRepository = bibliotecaRepository;
        this.leitorRepository = leitorRepository;
        this.multaService = multaService;
        this.valorDiariaMulta = valorDiariaMulta;
    }

    @Transactional(readOnly = true)
    public Page<EmprestimoResponse> listar(String q, String status, Pageable pageable) {
        String term = trimToNull(q);
        String pattern = term == null ? null : "%" + term.toLowerCase(Locale.ROOT) + "%";
        StatusEmprestimo statusFiltro = parseStatus(status);
        Pageable safePageable = sanitizePageable(pageable);

        Page<EmprestimoModel> result = repository.findAll(
                (root, query, cb) -> {
                    List<Predicate> predicates = new ArrayList<>();

                    if (pattern != null) {
                        Join<EmprestimoModel, BibliotecaModel> livro = root.join("livro", JoinType.INNER);
                        Join<EmprestimoModel, LeitorModel> leitor = root.join("leitor", JoinType.INNER);
                        predicates.add(cb.or(
                                cb.like(cb.lower(livro.get("titulo")), pattern),
                                cb.like(cb.lower(livro.get("autor")), pattern),
                                cb.like(cb.lower(leitor.get("nome")), pattern),
                                cb.like(cb.lower(leitor.get("email")), pattern)));
                    }

                    if (statusFiltro != null) {
                        predicates.add(cb.equal(root.get("status"), statusFiltro));
                    }

                    return cb.and(predicates.toArray(Predicate[]::new));
                },
                safePageable);

        return result.map(EmprestimoMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public EmprestimoResponse buscar(Long id) {
        return EmprestimoMapper.toResponse(findEntity(id));
    }

    @Transactional
    public EmprestimoResponse criar(EmprestimoRequest request) {
        BibliotecaModel livro = bibliotecaRepository
                .findById(request.livroId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Livro não encontrado com id " + request.livroId()));
        LeitorModel leitor = leitorRepository
                .findById(request.leitorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leitor não encontrado com id " + request.leitorId()));

        if (!leitor.isAtivo()) {
            throw new ConflictException("Leitor inativo não pode realizar empréstimos.");
        }
        if (multaService.existePendentePorLeitor(leitor.getId())) {
            throw new ConflictException(
                    "Leitor possui multas pendentes. Regularize antes de novos empréstimos.");
        }
        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new ConflictException("Não há exemplares disponíveis para este livro.");
        }
        if (repository.existsByLeitorIdAndLivroIdAndStatus(
                leitor.getId(), livro.getId(), StatusEmprestimo.ATIVO)) {
            throw new ConflictException("Este leitor já possui um empréstimo ativo deste livro.");
        }

        LocalDate hoje = LocalDate.now();
        LocalDate dataEmprestimo = request.dataEmprestimo() == null ? hoje : request.dataEmprestimo();
        if (dataEmprestimo.isAfter(hoje)) {
            throw new IllegalArgumentException("Data do empréstimo não pode ser futura.");
        }

        LocalDate dataPrevista = request.dataPrevistaDevolucao();
        if (dataPrevista.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException(
                    "Data prevista de devolução não pode ser anterior à data do empréstimo.");
        }

        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() - 1);
        bibliotecaRepository.save(livro);

        EmprestimoModel entity = new EmprestimoModel();
        entity.setLivro(livro);
        entity.setLeitor(leitor);
        entity.setDataEmprestimo(dataEmprestimo);
        entity.setDataPrevistaDevolucao(dataPrevista);
        entity.setStatus(StatusEmprestimo.ATIVO);

        return EmprestimoMapper.toResponse(repository.save(entity));
    }

    @Transactional
    public EmprestimoResponse devolver(Long id) {
        EmprestimoModel entity = findEntity(id);
        if (entity.getStatus() == StatusEmprestimo.DEVOLVIDO || entity.getDataDevolucao() != null) {
            throw new ConflictException("Este empréstimo já foi devolvido.");
        }

        entity.setDataDevolucao(LocalDate.now());
        entity.setStatus(StatusEmprestimo.DEVOLVIDO);

        BibliotecaModel livro = entity.getLivro();
        if (livro.getQuantidadeDisponivel() < livro.getQuantidadeTotal()) {
            livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() + 1);
            bibliotecaRepository.save(livro);
        }

        EmprestimoResponse response = EmprestimoMapper.toResponse(repository.save(entity));
        long diasAtraso = Math.max(
                0L, ChronoUnit.DAYS.between(entity.getDataPrevistaDevolucao(), entity.getDataDevolucao()));
        if (diasAtraso > 0) {
            multaService.registrarMulta(entity, diasAtraso, valorDiariaMulta);
        }
        return response;
    }

    private EmprestimoModel findEntity(Long id) {
        return repository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empréstimo não encontrado com id " + id));
    }

    private Pageable sanitizePageable(Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            return PageRequest.of(
                    0,
                    DEFAULT_PAGE_SIZE,
                    Sort.by(Sort.Order.desc("dataEmprestimo"), Sort.Order.desc("id")));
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
                ? Sort.by(Sort.Order.desc("dataEmprestimo"), Sort.Order.desc("id"))
                : Sort.by(safeOrders);
        return PageRequest.of(page, size, sort);
    }

    private static StatusEmprestimo parseStatus(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        try {
            return StatusEmprestimo.valueOf(trimmed.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Status inválido. Use ATIVO ou DEVOLVIDO.");
        }
    }

    private static String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
