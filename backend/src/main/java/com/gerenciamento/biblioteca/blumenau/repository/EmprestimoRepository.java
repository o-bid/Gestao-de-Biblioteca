package com.gerenciamento.biblioteca.blumenau.repository;

import com.gerenciamento.biblioteca.blumenau.model.EmprestimoModel;
import com.gerenciamento.biblioteca.blumenau.model.StatusEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface EmprestimoRepository
        extends JpaRepository<EmprestimoModel, Long>, JpaSpecificationExecutor<EmprestimoModel> {

    boolean existsByLeitorId(Long leitorId);

    boolean existsByLivroId(Long livroId);

    boolean existsByLeitorIdAndLivroIdAndStatus(Long leitorId, Long livroId, StatusEmprestimo status);
}
