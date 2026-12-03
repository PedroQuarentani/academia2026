package com.curso.academia2026.repository;

import com.curso.academia2026.domain.Instrutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface InstrutorRepository extends JpaRepository<Instrutor, Long>, JpaSpecificationExecutor<Instrutor> {
    boolean existsByPessoaId(Long pessoaId);
    boolean existsByMatricula(String matricula);
    boolean existsByMatriculaAndIdNot(String matricula, Long id);

    @EntityGraph(attributePaths = "pessoa")
    Optional<Instrutor> findOneById(Long id);

    @Override
    @EntityGraph(attributePaths = "pessoa")
    Page<Instrutor> findAll(Specification<Instrutor> specification, Pageable pageable);
}
