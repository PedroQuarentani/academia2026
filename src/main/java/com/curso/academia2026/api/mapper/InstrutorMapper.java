package com.curso.academia2026.api.mapper;

import com.curso.academia2026.api.dto.InstrutorResponse;
import com.curso.academia2026.domain.Instrutor;
import com.curso.academia2026.domain.Pessoa;
import org.springframework.stereotype.Component;

@Component
public class InstrutorMapper {
    public InstrutorResponse toResponse(Instrutor instrutor) {
        Pessoa pessoa = instrutor.getPessoa();
        return new InstrutorResponse(instrutor.getId(), pessoa.getId(), pessoa.getNome(), pessoa.getEmail(),
                pessoa.getCpf(), pessoa.getStatus(), instrutor.getMatricula(), instrutor.getFuncao(),
                instrutor.getDataAdmissao());
    }
}
