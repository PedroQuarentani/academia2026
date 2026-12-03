package com.curso.academia2026.api.dto;

import com.curso.academia2026.domain.StatusMatricula;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record MatriculaResponse(Long id, Long alunoId, String alunoNome,
                            Long instrutorId, String instrutorNome,
                            LocalDateTime dataMatricula, StatusMatricula status,
                            List<ItemMatriculaResponse> itens, BigDecimal total) { }
