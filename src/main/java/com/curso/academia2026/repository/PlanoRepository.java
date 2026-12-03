package com.curso.academia2026.repository;

import com.curso.academia2026.domain.Plano;
import com.curso.academia2026.domain.Status;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PlanoRepository extends
        JpaRepository<Plano, Long>,
        JpaSpecificationExecutor<Plano> {

    Optional<Plano> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    List<Plano> findByModalidadeId(Long modalidadeId);

    boolean existsByModalidadeId(Long modalidadeId);

    List<Plano> findByStatus(Status status);

    @EntityGraph(attributePaths = {"modalidade", "fornecedor"})
    @Query("select p from Plano p order by p.id")
    List<Plano> buscarTodosComRelacionamentos();

    @EntityGraph(attributePaths = {"modalidade", "fornecedor"})
    @Query("select p from Plano p where p.id = :id")
    Optional<Plano> buscarPorIdComRelacionamentos(@Param("id") Long id);

    @Override
    @EntityGraph(attributePaths = {"modalidade", "fornecedor"})
    Page<Plano> findAll(Specification<Plano> specification, Pageable pageable);
}
