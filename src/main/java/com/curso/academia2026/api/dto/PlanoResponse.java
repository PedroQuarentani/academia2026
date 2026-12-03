package com.curso.academia2026.api.dto;

import com.curso.academia2026.domain.Status;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Representação completa de um plano")
public record PlanoResponse(
        @Schema(description = "Identificador do plano", example = "1")
        Long id,
        @Schema(description = "Código único do plano", example = "7890000000001")
        String codigo,
        @Schema(description = "Descrição comercial", example = "Caderno universitário")
        String descricao,
        @Schema(description = "Saldo atual", example = "10.000")
        BigDecimal duracaoMeses,
        @Schema(description = "Preço atual por unidade", example = "18.90")
        BigDecimal mensalidade,
        @Schema(description = "Limite usado para indicar reposição", example = "3.000")
        BigDecimal duracaoMinima,
        @Schema(description = "Saldo multiplicado pelo valor unitário", example = "189.00")
        BigDecimal valorTotal,
        @Schema(description = "Data de entrada do plano no cadastro", example = "2026-09-29")
        LocalDate dataCadastro,
        @Schema(description = "Situação do plano", example = "ATIVO")
        Status status,
        @Schema(description = "Identificador do grupo", example = "1")
        Long modalidadeId,
        @Schema(description = "Nome do grupo", example = "Papelaria")
        String modalidadeNome,
        @Schema(description = "Identificador do fornecedor, quando associado", example = "1",
                nullable = true)
        Long fornecedorId,
        @Schema(description = "Razão social do fornecedor, quando associado",
                example = "Papelaria Central Ltda.", nullable = true)
        String fornecedorRazaoSocial) {
}
