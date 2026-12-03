package com.curso.academia2026.repository;

import com.curso.academia2026.domain.Modalidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ModalidadeRepository extends
        JpaRepository<Modalidade, Long>,
        JpaSpecificationExecutor<Modalidade> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    Optional<Modalidade> findByNomeIgnoreCase(String nome);
}
