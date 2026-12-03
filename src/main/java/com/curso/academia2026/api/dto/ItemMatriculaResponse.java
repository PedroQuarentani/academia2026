package com.curso.academia2026.api.dto;

import java.math.BigDecimal;

public record ItemMatriculaResponse(Long id, Long planoId, String planoDescricao,
                                BigDecimal quantidade, BigDecimal mensalidade,
                                BigDecimal subtotal) { }
