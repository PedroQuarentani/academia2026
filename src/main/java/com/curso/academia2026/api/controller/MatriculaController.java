package com.curso.academia2026.api.controller;

import com.curso.academia2026.api.dto.*;
import com.curso.academia2026.api.exception.ApiError;
import com.curso.academia2026.api.mapper.MatriculaMapper;
import com.curso.academia2026.application.MatriculaService;
import com.curso.academia2026.domain.StatusMatricula;
import com.curso.academia2026.domain.Matricula;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;

@Tag(name = "Matriculas", description = "Matricula, itens, total histórico e baixa transacional de estoque")
@RestController @RequestMapping("/api/matriculas")
public class MatriculaController {
    private final MatriculaService service; private final MatriculaMapper mapper;
    public MatriculaController(MatriculaService service, MatriculaMapper mapper) { this.service = service; this.mapper = mapper; }

    @Operation(summary = "Abrir matricula", description = "Cria uma matricula ABERTA para um aluno e um instrutor ativos.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Matricula aberta"),
            @ApiResponse(responseCode = "400", description = "Participante inativo ou função incompatível", content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Aluno ou instrutor não encontrado", content = @Content(schema = @Schema(implementation = ApiError.class)))})
    @PostMapping public ResponseEntity<MatriculaResponse> cadastrar(@Valid @RequestBody MatriculaRequest request) {
        Matricula matricula = service.cadastrar(request.alunoId(), request.instrutorId());
        return ResponseEntity.created(URI.create("/api/matriculas/" + matricula.getId())).body(mapper.toResponse(matricula));
    }

    @Operation(summary = "Consultar matricula por ID", description = "Retorna participantes, itens, preços históricos e total.")
    @GetMapping("/{id}") public MatriculaResponse buscar(@PathVariable Long id) { return mapper.toResponse(service.buscarPorId(id)); }

    @Operation(summary = "Pesquisar matriculas", description = "Filtra por status, participantes e intervalo inclusivo de datas.")
    @GetMapping public PaginaResponse<MatriculaResumoResponse> pesquisar(@RequestParam(required = false) StatusMatricula status,
            @RequestParam(required = false) Long alunoId, @RequestParam(required = false) Long instrutorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicial,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFinal,
            @PageableDefault(size = 20, sort = "dataMatricula", direction = Sort.Direction.DESC) Pageable pageable) {
        return PaginaResponse.de(service.pesquisar(status, alunoId, instrutorId, dataInicial, dataFinal, pageable), mapper::toResumo);
    }

    @Operation(summary = "Adicionar item", description = "Captura o preço atual do plano; somente matriculas abertas aceitam itens.")
    @PostMapping("/{id}/itens") public MatriculaResponse adicionarItem(@PathVariable Long id, @Valid @RequestBody ItemMatriculaRequest request) {
        return mapper.toResponse(service.adicionarItem(id, request.planoId(), request.quantidade()));
    }

    @Operation(summary = "Remover item", description = "Remove um item enquanto a matricula estiver aberta.")
    @DeleteMapping("/{matriculaId}/itens/{itemId}") public MatriculaResponse removerItem(@PathVariable Long matriculaId, @PathVariable Long itemId) {
        return mapper.toResponse(service.removerItem(matriculaId, itemId));
    }

    @Operation(summary = "Finalizar matricula", description = "Valida toda a matricula, bloqueia os planos em ordem determinística e baixa o estoque na mesma transação.")
    @PostMapping("/{id}/finalizacao") public MatriculaResponse finalizar(@PathVariable Long id) {
        return mapper.toResponse(service.finalizar(id));
    }

    @Operation(summary = "Cancelar matricula", description = "Cancela uma matricula ainda aberta; como não houve baixa, não há estorno de estoque.")
    @PostMapping("/{id}/cancelamento") public MatriculaResponse cancelar(@PathVariable Long id) {
        return mapper.toResponse(service.cancelar(id));
    }
}
