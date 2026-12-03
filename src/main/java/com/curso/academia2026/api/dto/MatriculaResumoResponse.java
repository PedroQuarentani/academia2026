package com.curso.academia2026.api.dto;

import com.curso.academia2026.domain.StatusMatricula;

import java.time.LocalDateTime;

public record MatriculaResumoResponse(Long id, Long alunoId, String alunoNome,
                                  Long instrutorId, String instrutorNome,
                                  LocalDateTime dataMatricula, StatusMatricula status) { }
