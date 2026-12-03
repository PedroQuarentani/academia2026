package com.curso.academia2026.api.mapper;

import com.curso.academia2026.api.dto.ItemMatriculaResponse;
import com.curso.academia2026.api.dto.MatriculaResponse;
import com.curso.academia2026.api.dto.MatriculaResumoResponse;
import com.curso.academia2026.domain.ItemMatricula;
import com.curso.academia2026.domain.Matricula;
import org.springframework.stereotype.Component;

@Component
public class MatriculaMapper {
    public MatriculaResponse toResponse(Matricula matricula) {
        return new MatriculaResponse(matricula.getId(), matricula.getAluno().getId(), matricula.getAluno().getPessoa().getNome(),
                matricula.getVendedor().getId(), matricula.getVendedor().getPessoa().getNome(), matricula.getDataMatricula(),
                matricula.getStatus(), matricula.getItens().stream().map(this::toItemResponse).toList(), matricula.calcularTotal());
    }

    public MatriculaResumoResponse toResumo(Matricula matricula) {
        return new MatriculaResumoResponse(matricula.getId(), matricula.getAluno().getId(),
                matricula.getAluno().getPessoa().getNome(), matricula.getVendedor().getId(),
                matricula.getVendedor().getPessoa().getNome(), matricula.getDataMatricula(), matricula.getStatus());
    }

    private ItemMatriculaResponse toItemResponse(ItemMatricula item) {
        return new ItemMatriculaResponse(item.getId(), item.getPlano().getId(), item.getPlano().getDescricao(),
                item.getQuantidade(), item.getMensalidade(), item.calcularSubtotal());
    }
}
