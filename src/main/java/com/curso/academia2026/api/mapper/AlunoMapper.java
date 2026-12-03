package com.curso.academia2026.api.mapper;

import com.curso.academia2026.api.dto.AlunoResponse;
import com.curso.academia2026.domain.Aluno;
import com.curso.academia2026.domain.Pessoa;
import org.springframework.stereotype.Component;

@Component
public class AlunoMapper {
    public AlunoResponse toResponse(Aluno aluno) {
        Pessoa pessoa = aluno.getPessoa();
        return new AlunoResponse(aluno.getId(), pessoa.getId(), pessoa.getNome(), pessoa.getEmail(),
                pessoa.getCpf(), aluno.getTelefone(), pessoa.getStatus());
    }
}
