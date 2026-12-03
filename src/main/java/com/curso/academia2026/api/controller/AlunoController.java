package com.curso.academia2026.api.controller;

import com.curso.academia2026.api.dto.*;
import com.curso.academia2026.api.mapper.AlunoMapper;
import com.curso.academia2026.application.AlunoService;
import com.curso.academia2026.domain.Aluno;
import com.curso.academia2026.domain.Status;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Tag(name = "Alunos", description = "Papel comercial associado a uma pessoa")
@RestController @RequestMapping("/api/alunos")
public class AlunoController {
    private final AlunoService service; private final AlunoMapper mapper;
    public AlunoController(AlunoService service, AlunoMapper mapper) { this.service = service; this.mapper = mapper; }

    @Operation(summary = "Cadastrar aluno", description = "Associa o papel Aluno a uma pessoa ativa já cadastrada.")
    @PostMapping public ResponseEntity<AlunoResponse> cadastrar(@Valid @RequestBody AlunoRequest request) {
        Aluno aluno = service.cadastrar(request.pessoaId(), request.telefone());
        return ResponseEntity.created(URI.create("/api/alunos/" + aluno.getId())).body(mapper.toResponse(aluno));
    }
    @Operation(summary = "Consultar aluno por ID")
    @GetMapping("/{id}") public AlunoResponse buscar(@PathVariable Long id) { return mapper.toResponse(service.buscarPorId(id)); }
    @Operation(summary = "Pesquisar alunos")
    @GetMapping public PaginaResponse<AlunoResponse> pesquisar(@RequestParam(required = false) String nome,
            @RequestParam(required = false) String cpf, @RequestParam(required = false) Status status,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return PaginaResponse.de(service.pesquisar(nome, cpf, status, pageable), mapper::toResponse);
    }
    @Operation(summary = "Alterar aluno", description = "Altera os dados próprios do papel. Nome, e-mail e CPF são alterados em /api/pessoas/{id}.")
    @PutMapping("/{id}") public AlunoResponse alterar(@PathVariable Long id, @Valid @RequestBody AlunoAtualizacaoRequest request) {
        return mapper.toResponse(service.alterar(id, request.telefone()));
    }
}
