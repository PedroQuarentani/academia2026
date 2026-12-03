package com.curso.academia2026.api.controller;

import com.curso.academia2026.api.dto.PlanoRequest;
import com.curso.academia2026.api.dto.PlanoAtualizacaoRequest;
import com.curso.academia2026.api.dto.PlanoResponse;
import com.curso.academia2026.api.dto.MovimentacaoEstoqueRequest;
import com.curso.academia2026.api.dto.PaginaResponse;
import com.curso.academia2026.api.dto.StatusRequest;
import com.curso.academia2026.api.exception.ApiError;
import com.curso.academia2026.api.mapper.PlanoMapper;
import com.curso.academia2026.application.PlanoService;
import com.curso.academia2026.domain.Plano;
import com.curso.academia2026.domain.Status;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Tag(name = "Planos", description = "Cadastro, consulta e movimentação de estoque")
@RestController
@RequestMapping("/api/planos")
public class PlanoController {

    private final PlanoService service;
    private final PlanoMapper mapper;

    public PlanoController(PlanoService service, PlanoMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @Operation(summary = "Cadastrar plano",
            description = "Cria um plano ativo associado a um grupo e, opcionalmente, a um fornecedor.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Plano cadastrado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Grupo ou fornecedor não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Código de barras já utilizado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping
    public ResponseEntity<PlanoResponse> cadastrar(
            @Valid @RequestBody PlanoRequest request) {
        Plano plano = mapper.toEntity(request);
        Plano cadastrado = service.cadastrar(
                plano,
                request.modalidadeId(),
                request.fornecedorId());
        URI location = URI.create("/api/planos/" + cadastrado.getId());
        return ResponseEntity.created(location).body(mapper.toResponse(cadastrado));
    }

    @Operation(summary = "Consultar plano por ID",
            description = "Retorna a representação completa usada na visualização e na tela de alteração.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Plano encontrado"),
            @ApiResponse(responseCode = "404", description = "Plano não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/{id}")
    public PlanoResponse buscarPorId(
            @Parameter(description = "Identificador do plano", example = "1")
            @PathVariable Long id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @Operation(summary = "Pesquisar planos",
            description = "Combina filtros opcionais e executa paginação e ordenação no banco de dados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pesquisa executada"),
            @ApiResponse(responseCode = "400", description = "Paginação ou ordenação inválida",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping
    public PaginaResponse<PlanoResponse> pesquisar(
            @Parameter(description = "Trecho da descrição, sem diferenciar maiúsculas de minúsculas",
                    example = "caderno")
            @RequestParam(required = false) String descricao,
            @Parameter(description = "Status exato do plano", example = "ATIVO")
            @RequestParam(required = false) Status status,
            @Parameter(description = "Identificador do grupo", example = "1")
            @RequestParam(required = false) Long modalidadeId,
            @Parameter(description = "Identificador do fornecedor", example = "1")
            @RequestParam(required = false) Long fornecedorId,
            @Parameter(description = "Quando verdadeiro, retorna planos com saldo abaixo do mínimo",
                    example = "true")
            @RequestParam(required = false) Boolean abaixoDuracaoMinima,
            @Parameter(description = "Parâmetros page, size e sort. A página começa em zero.")
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return PaginaResponse.de(
                service.pesquisar(
                        descricao,
                        status,
                        modalidadeId,
                        fornecedorId,
                        abaixoDuracaoMinima,
                        pageable),
                mapper::toResponse);
    }

    @Operation(summary = "Alterar plano",
            description = "Substitui descrição, preço, estoque mínimo, grupo e fornecedor. "
                    + "Código, saldo e status possuem fluxos próprios.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Plano alterado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Plano, grupo ou fornecedor não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Operação incompatível com a integridade dos dados",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}")
    public PlanoResponse alterar(
            @Parameter(description = "Identificador do plano", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody PlanoAtualizacaoRequest request) {
        return mapper.toResponse(service.alterar(
                id,
                request.descricao(),
                request.mensalidade(),
                request.duracaoMinima(),
                request.modalidadeId(),
                request.fornecedorId()));
    }

    @Operation(summary = "Ativar ou inativar plano",
            description = "Executa uma transição explícita de status sem alterar os demais campos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status alterado"),
            @ApiResponse(responseCode = "400", description = "Status inválido",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Plano não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}/status")
    public PlanoResponse alterarStatus(
            @Parameter(description = "Identificador do plano", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {
        return mapper.toResponse(service.alterarStatus(id, request.status()));
    }

    @Operation(summary = "Receber estoque",
            description = "Bloqueia o plano e soma uma quantidade positiva ao saldo atual. Repetir a chamada repete o efeito.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrada registrada"),
            @ApiResponse(responseCode = "400", description = "Quantidade inválida",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Plano não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/{id}/duracao/aumentos")
    public PlanoResponse aumentarDuracao(
            @Parameter(description = "Identificador do plano", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        return mapper.toResponse(service.aumentarDuracao(id, request.quantidade()));
    }

    @Operation(summary = "Retirar estoque",
            description = "Bloqueia o plano e subtrai uma quantidade positiva sem permitir saldo negativo. Repetir a chamada repete o efeito.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Saída registrada"),
            @ApiResponse(responseCode = "400", description = "Quantidade inválida ou saldo insuficiente",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Plano não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/{id}/duracao/reducoes")
    public PlanoResponse reduzirDuracao(
            @Parameter(description = "Identificador do plano", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        return mapper.toResponse(service.reduzirDuracao(id, request.quantidade()));
    }

    @Operation(summary = "Excluir plano", description = "Exclui fisicamente o plano informado.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Plano excluído"),
            @ApiResponse(responseCode = "404", description = "Plano não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Plano referenciado por outro registro",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Identificador do plano", example = "1")
            @PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
