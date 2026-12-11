package com.gerenciamento.biblioteca.blumenau.service;

@Service
@RequiredArgsConstructor
public class BibliotecaService {

    private final BibliotecaRepository repository;
    private final BibliotecaMapper mapper;

    @Transactional(readOnly = true)
    public Page<LivroResponse> listar(Pageable pageable, String q) { /* ... */ }

    @Transactional(readOnly = true)
    public LivroResponse buscar(Long id) { /* ... */ }

    @Transactional
    public LivroResponse criar(LivroCreateRequest request) { /* ... */ }

    @Transactional
    public LivroResponse atualizar(Long id, LivroUpdateRequest request) { /* ... */ }

    @Transactional
    public void remover(Long id) { /* ... */ }
}
