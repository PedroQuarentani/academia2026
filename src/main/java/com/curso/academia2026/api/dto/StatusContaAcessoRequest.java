package com.curso.academia2026.api.dto;

import com.curso.academia2026.domain.StatusContaAcesso;
import jakarta.validation.constraints.NotNull;

public record StatusContaAcessoRequest(
        @NotNull(message = "Status é obrigatório")
        StatusContaAcesso status) {
}
