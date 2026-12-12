package com.gerenciamento.biblioteca.blumenau.repository;

import com.gerenciamento.biblioteca.blumenau.model.MultaModel;
import com.gerenciamento.biblioteca.blumenau.model.StatusMulta;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MultaRepository
        extends JpaRepository<MultaModel, Long>, JpaSpecificationExecutor<MultaModel> {

    boolean existsByLeitorIdAndStatus(Long leitorId, StatusMulta status);

    boolean existsByEmprestimoId(Long emprestimoId);

    Optional<MultaModel> findByEmprestimoId(Long emprestimoId);
}
