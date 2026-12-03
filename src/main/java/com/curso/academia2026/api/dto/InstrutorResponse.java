package com.curso.academia2026.api.dto;

import com.curso.academia2026.domain.FuncaoInstrutor;
import com.curso.academia2026.domain.Status;

import java.time.LocalDate;

public record InstrutorResponse(Long id, Long pessoaId, String nome, String email,
                                  String cpf, Status status, String matricula,
                                  FuncaoInstrutor funcao, LocalDate dataAdmissao) { }
