package com.curso.academia2026.api.mapper;

import com.curso.academia2026.api.dto.ModalidadeResponse;
import com.curso.academia2026.domain.Modalidade;
import org.springframework.stereotype.Component;

@Component
public class ModalidadeMapper {

    public ModalidadeResponse toResponse(Modalidade grupo) {
        return new ModalidadeResponse(
                grupo.getId(),
                grupo.getNome(),
                grupo.getStatus());
    }
}
