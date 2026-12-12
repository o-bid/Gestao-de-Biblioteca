package com.gerenciamento.biblioteca.blumenau.repository;

import com.gerenciamento.biblioteca.blumenau.model.MultaModel;
import com.gerenciamento.biblioteca.blumenau.model.StatusMulta;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MultaRepository
        extends JpaRepository<MultaModel, Long>, JpaSpecificationExecutor<MultaModel> {

    boolean existsByLeitorIdAndStatus(Long leitorId, StatusMulta status);

    boolean existsByEmprestimoId(Long emprestimoId);

    Optional<MultaModel> findByEmprestimoId(Long emprestimoId);

    long countByStatus(StatusMulta status);

    List<MultaModel> findTop5ByOrderByCriadoEmDesc();

    @Query("select coalesce(sum(m.valor), 0) from MultaModel m where m.status = :status")
    BigDecimal somarValorPorStatus(@Param("status") StatusMulta status);
}
