package com.gerenciamento.biblioteca.blumenau.controller;

import com.gerenciamento.biblioteca.blumenau.dto.MultaResponse;
import com.gerenciamento.biblioteca.blumenau.service.MultaService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/multas")
public class MultaController {

    private final MultaService service;

    public MultaController(MultaService service) {
        this.service = service;
    }

    @GetMapping
    public Page<MultaResponse> listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20, sort = "criadoEm", direction = Sort.Direction.DESC)
                    Pageable pageable) {
        return service.listar(q, status, pageable);
    }

    @GetMapping("/{id}")
    public MultaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping("/{id}/pagamento")
    public MultaResponse pagar(@PathVariable Long id) {
        return service.pagar(id);
    }
}
