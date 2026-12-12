package com.gerenciamento.biblioteca.blumenau.repository;

import com.gerenciamento.biblioteca.blumenau.model.BibliotecaModel;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface BibliotecaRepository
        extends JpaRepository<BibliotecaModel, Long>, JpaSpecificationExecutor<BibliotecaModel> {

    Optional<BibliotecaModel> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    @Query("select coalesce(sum(l.quantidadeTotal), 0) from BibliotecaModel l")
    long somarQuantidadeTotal();

    @Query("select coalesce(sum(l.quantidadeDisponivel), 0) from BibliotecaModel l")
    long somarQuantidadeDisponivel();
}
