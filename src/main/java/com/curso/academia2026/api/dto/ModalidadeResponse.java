package com.curso.academia2026.api.dto;

import com.curso.academia2026.domain.Status;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representação de um grupo de planos")
public record ModalidadeResponse(
        @Schema(description = "Identificador do grupo", example = "1")
        Long id,
        @Schema(description = "Nome do grupo", example = "Papelaria")
        String nome,
        @Schema(description = "Situação do grupo", example = "ATIVO")
        Status status) {
}
