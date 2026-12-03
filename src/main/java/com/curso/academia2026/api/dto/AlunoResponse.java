package com.curso.academia2026.api.dto;

import com.curso.academia2026.domain.Status;

public record AlunoResponse(Long id, Long pessoaId, String nome, String email,
                              String cpf, String telefone, Status status) { }
