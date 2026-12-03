package com.curso.academia2026.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record MatriculaRequest(
        @NotNull @Schema(example = "1") Long alunoId,
        @NotNull @Schema(example = "1") Long instrutorId) { }
