package com.gerenciamento.biblioteca.blumenau.repository;

import com.gerenciamento.biblioteca.blumenau.model.BibliotecaModel;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BibliotecaRepository
        extends JpaRepository<BibliotecaModel, Long>, JpaSpecificationExecutor<BibliotecaModel> {

    Optional<BibliotecaModel> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);
}
