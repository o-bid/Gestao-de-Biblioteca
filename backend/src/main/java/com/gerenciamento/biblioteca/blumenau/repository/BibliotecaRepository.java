package com.gerenciamento.biblioteca.blumenau.repository;

public interface BibliotecaRepository extends JpaRepository<BibliotecaModel, Long> {
    Optional<BibliotecaModel> findByIsbn(String isbn);
    boolean existsByIsbn(String isbn);
}
