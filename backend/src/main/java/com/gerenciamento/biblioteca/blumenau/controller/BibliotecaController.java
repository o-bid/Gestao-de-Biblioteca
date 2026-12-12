package com.gerenciamento.biblioteca.blumenau.controller;

import com.gerenciamento.biblioteca.blumenau.dto.BibliotecaRequest;
import com.gerenciamento.biblioteca.blumenau.dto.BibliotecaResponse;
import com.gerenciamento.biblioteca.blumenau.service.BibliotecaService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/biblioteca")
public class BibliotecaController {

    private final BibliotecaService service;

    public BibliotecaController(BibliotecaService service) {
        this.service = service;
    }

    @GetMapping
    public Page<BibliotecaResponse> listar(
            @PageableDefault(size = 20, sort = "titulo", direction = Sort.Direction.ASC)
                    Pageable pageable,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String categoria) {
        return service.listar(pageable, q, categoria);
    }

    @GetMapping("/{id}")
    public BibliotecaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<BibliotecaResponse> criar(@Valid @RequestBody BibliotecaRequest request) {
        BibliotecaResponse created = service.criar(request);
        return ResponseEntity.created(URI.create("/api/biblioteca/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public BibliotecaResponse atualizar(
            @PathVariable Long id, @Valid @RequestBody BibliotecaRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
