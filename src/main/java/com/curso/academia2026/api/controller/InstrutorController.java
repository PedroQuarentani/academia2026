package com.curso.academia2026.api.controller;

import com.curso.academia2026.api.dto.*;
import com.curso.academia2026.api.mapper.InstrutorMapper;
import com.curso.academia2026.application.InstrutorService;
import com.curso.academia2026.domain.Instrutor;
import com.curso.academia2026.domain.FuncaoInstrutor;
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

@Tag(name = "Instrutores", description = "Vínculo profissional e função de negócio")
@RestController @RequestMapping("/api/instrutores")
public class InstrutorController {
    private final InstrutorService service; private final InstrutorMapper mapper;
    public InstrutorController(InstrutorService service, InstrutorMapper mapper) { this.service = service; this.mapper = mapper; }

    @Operation(summary = "Cadastrar instrutor", description = "Associa um vínculo profissional a uma pessoa ativa.")
    @PostMapping public ResponseEntity<InstrutorResponse> cadastrar(@Valid @RequestBody InstrutorRequest request) {
        Instrutor c = service.cadastrar(request.pessoaId(), request.matricula(), request.funcao(), request.dataAdmissao());
        return ResponseEntity.created(URI.create("/api/instrutores/" + c.getId())).body(mapper.toResponse(c));
    }
    @Operation(summary = "Consultar instrutor por ID")
    @GetMapping("/{id}") public InstrutorResponse buscar(@PathVariable Long id) { return mapper.toResponse(service.buscarPorId(id)); }
    @Operation(summary = "Pesquisar instrutores")
    @GetMapping public PaginaResponse<InstrutorResponse> pesquisar(@RequestParam(required = false) String nome,
            @RequestParam(required = false) FuncaoInstrutor funcao, @RequestParam(required = false) Status status,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return PaginaResponse.de(service.pesquisar(nome, funcao, status, pageable), mapper::toResponse);
    }
    @Operation(summary = "Alterar instrutor", description = "Altera matrícula e função de negócio; não concede permissões de acesso.")
    @PutMapping("/{id}") public InstrutorResponse alterar(@PathVariable Long id, @Valid @RequestBody InstrutorAtualizacaoRequest request) {
        return mapper.toResponse(service.alterar(id, request.matricula(), request.funcao()));
    }
}
