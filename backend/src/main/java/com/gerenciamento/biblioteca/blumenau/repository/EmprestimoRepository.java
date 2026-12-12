package com.gerenciamento.biblioteca.blumenau.repository;

import com.gerenciamento.biblioteca.blumenau.model.EmprestimoModel;
import com.gerenciamento.biblioteca.blumenau.model.StatusEmprestimo;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EmprestimoRepository
        extends JpaRepository<EmprestimoModel, Long>, JpaSpecificationExecutor<EmprestimoModel> {

    boolean existsByLeitorId(Long leitorId);

    boolean existsByLivroId(Long livroId);

    boolean existsByLeitorIdAndLivroIdAndStatus(Long leitorId, Long livroId, StatusEmprestimo status);

    long countByStatus(StatusEmprestimo status);

    long countByStatusAndDataPrevistaDevolucaoBefore(StatusEmprestimo status, LocalDate data);

    List<EmprestimoModel> findTop5ByOrderByCriadoEmDesc();
}
