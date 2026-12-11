package com.gerenciamento.biblioteca.blumenau.controller;

@RestController
@RequestMapping("/api/biblioteca")
@RequiredArgsConstructor
public class BibliotecaController {

    private final BibliotecaService service;

    @GetMapping
    public Page<LivroResponse> listar(Pageable pageable, @RequestParam(required = false) String q) {
        return service.listar(pageable, q);
    }

    @GetMapping("/{id}")
    public LivroResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<LivroResponse> criar(@Valid @RequestBody LivroCreateRequest request) {
        LivroResponse created = service.criar(request);
        return ResponseEntity.created(java.net.URI.create("/api/biblioteca/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public LivroResponse atualizar(@PathVariable Long id, @Valid @RequestBody LivroUpdateRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}