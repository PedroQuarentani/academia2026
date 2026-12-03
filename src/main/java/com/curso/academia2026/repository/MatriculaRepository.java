package com.curso.academia2026.repository;

import com.curso.academia2026.domain.Matricula;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface MatriculaRepository extends JpaRepository<Matricula, Long>, JpaSpecificationExecutor<Matricula> {
    @EntityGraph(attributePaths = {"aluno.pessoa", "instrutor.pessoa", "itens.plano"})
    Optional<Matricula> findOneById(Long id);

    @Override
    @EntityGraph(attributePaths = {"aluno.pessoa", "instrutor.pessoa"})
    Page<Matricula> findAll(Specification<Matricula> specification, Pageable pageable);
}
