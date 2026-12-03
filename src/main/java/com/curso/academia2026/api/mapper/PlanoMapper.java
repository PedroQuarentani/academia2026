package com.curso.academia2026.api.mapper;

import com.curso.academia2026.api.dto.PlanoRequest;
import com.curso.academia2026.api.dto.PlanoResponse;
import com.curso.academia2026.domain.Fornecedor;
import com.curso.academia2026.domain.Plano;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class PlanoMapper {

    public Plano toEntity(PlanoRequest request) {
        return new Plano(
                request.codigo(),
                request.descricao(),
                request.duracaoMeses(),
                request.mensalidade(),
                request.duracaoMinima(),
                LocalDate.now());
    }

    public PlanoResponse toResponse(Plano plano) {
        Fornecedor fornecedor = plano.getFornecedor();

        return new PlanoResponse(
                plano.getId(),
                plano.getCodigo(),
                plano.getDescricao(),
                plano.getDuracaoMeses(),
                plano.getMensalidade(),
                plano.getDuracaoMinima(),
                plano.calcularValorTotal(),
                plano.getDataCadastro(),
                plano.getStatus(),
                plano.getModalidade().getId(),
                plano.getModalidade().getNome(),
                fornecedor == null ? null : fornecedor.getId(),
                fornecedor == null ? null : fornecedor.getRazaoSocial());
    }
}
