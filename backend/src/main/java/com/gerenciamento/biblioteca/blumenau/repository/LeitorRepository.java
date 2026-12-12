package com.gerenciamento.biblioteca.blumenau.repository;

import com.gerenciamento.biblioteca.blumenau.model.LeitorModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LeitorRepository extends JpaRepository<LeitorModel, Long>, JpaSpecificationExecutor<LeitorModel> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByDocumento(String documento);

    boolean existsByDocumentoAndIdNot(String documento, Long id);
}
