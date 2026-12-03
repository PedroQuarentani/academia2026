package com.curso.academia2026.api.dto;

import com.curso.academia2026.domain.FuncaoInstrutor;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InstrutorAtualizacaoRequest(
        @NotBlank @Size(max = 30) @Schema(example = "VEN-001") String matricula,
        @NotNull @Schema(example = "GERENTE") FuncaoInstrutor funcao) { }
