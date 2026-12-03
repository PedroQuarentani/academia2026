package com.curso.academia2026.api.dto;

import com.curso.academia2026.domain.PerfilAcesso;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public record PerfisContaAcessoRequest(
        @NotEmpty(message = "Informe ao menos um perfil")
        Set<PerfilAcesso> perfis) {
}
