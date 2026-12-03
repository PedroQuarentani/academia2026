# Graph Report - academia2026  (2026-12-03)

## Corpus Check
- 150 files · ~28,096 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 11 file(s) not represented in the graph (top: .properties 6, (none) 2, .example 1)

## Summary
- 1141 nodes · 3964 edges · 52 communities (24 shown, 28 thin omitted)
- Extraction: 86% EXTRACTED · 14% INFERRED · 0% AMBIGUOUS · INFERRED: 550 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `abf10d93`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Matricula
- Pessoa
- SecurityConfig.java
- Fornecedor
- jakarta.persistence.Entity
- schema
- org.junit.jupiter.api.Test
- PlanoController.java
- ContaAcessoSecurityTest.java
- ApiError
- PessoaRepository
- org.springframework.transaction.annotation.Transactional
- Status
- TipoEventoSeguranca
- Modalidade
- PlanoRepository
- ContaAcesso
- SessaoRefreshToken
- MotivoRevogacaoRefreshToken
- SessaoAutenticacaoService
- Aluno
- ProtecaoAutenticacao
- io.swagger.v3.oas.annotations.Operation
- Plano
- ProtecaoAutenticacaoService
- ContaAcessoController.java
- PlanoTest
- MatriculaServiceTest.java
- Academia 2026
- ProtecaoAutenticacaoApiTest
- AutenticacaoController.java
- CicloTokenApiTest
- .loadUserByUsername
- ModalidadeController
- InstrutorRepository
- PlanoService
- AdministradorInicialRunner
- .adicionarPlano
- Tema do projeto
- PlanoServiceTest
- StatusContaAcesso
- PersistenciaJpaTest
- CredenciaisInvalidasException
- DocumentoFiscalApiTest
- Academia2026Application.java
- com.curso:academia2026

## God Nodes (most connected - your core abstractions)
1. `Plano` - 77 edges
2. `ContaAcesso` - 55 edges
3. `Pessoa` - 55 edges
4. `Status` - 52 edges
5. `Modalidade` - 49 edges
6. `Matricula` - 41 edges
7. `Instrutor` - 33 edges
8. `ApiError` - 32 edges
9. `Fornecedor` - 32 edges
10. `SessaoRefreshToken` - 32 edges

## Surprising Connections (you probably didn't know these)
- `AlunoController` --references--> `AlunoService`  [EXTRACTED]
  src/main/java/com/curso/academia2026/api/controller/AlunoController.java → src/main/java/com/curso/academia2026/application/AlunoService.java
- `AuditoriaSegurancaController` --references--> `AuditoriaSegurancaService`  [EXTRACTED]
  src/main/java/com/curso/academia2026/api/controller/AuditoriaSegurancaController.java → src/main/java/com/curso/academia2026/application/AuditoriaSegurancaService.java
- `AutenticacaoController` --references--> `AutenticacaoService`  [EXTRACTED]
  src/main/java/com/curso/academia2026/api/controller/AutenticacaoController.java → src/main/java/com/curso/academia2026/application/AutenticacaoService.java
- `ContaAcessoController` --references--> `ContaAcessoService`  [EXTRACTED]
  src/main/java/com/curso/academia2026/api/controller/ContaAcessoController.java → src/main/java/com/curso/academia2026/application/ContaAcessoService.java
- `FornecedorController` --references--> `FornecedorService`  [EXTRACTED]
  src/main/java/com/curso/academia2026/api/controller/FornecedorController.java → src/main/java/com/curso/academia2026/application/FornecedorService.java

## Import Cycles
- None detected.

## Communities (52 total, 28 thin omitted)

### Community 0 - "Matricula"
Cohesion: 0.06
Nodes (17): MatriculaController, ItemMatriculaRequest, ItemMatriculaResponse, MatriculaResponse, MatriculaResumoResponse, MatriculaMapper, MatriculaService, Matricula (+9 more)

### Community 1 - "Pessoa"
Cohesion: 0.06
Nodes (17): InstrutorController, PessoaController, InstrutorAtualizacaoRequest, InstrutorRequest, InstrutorResponse, PessoaRequest, PessoaResponse, InstrutorMapper (+9 more)

### Community 2 - "SecurityConfig.java"
Cohesion: 0.06
Nodes (7): TokenService, JwtConfig, JwtProperties, OpenApiConfig, ProtecaoAutenticacaoProperties, RefreshTokenProperties, SecurityConfig

### Community 3 - "Fornecedor"
Cohesion: 0.08
Nodes (8): CnpjValidator, CnpjValido, CpfValidator, CpfValido, DocumentoFiscal, Fornecedor, DocumentoFiscalTest, FornecedorTest

### Community 5 - "schema"
Cohesion: 0.08
Nodes (6): AlunoController, AlunoAtualizacaoRequest, AlunoRequest, AlunoResponse, MatriculaRequest, AlunoMapper

### Community 6 - "org.junit.jupiter.api.Test"
Cohesion: 0.15
Nodes (3): ContaAcessoSecurityTest, ModalidadeApiTest, PlanoApiTest

### Community 7 - "PlanoController.java"
Cohesion: 0.18
Nodes (4): AuditoriaSegurancaController, FornecedorController, HealthController, FornecedorMapper

### Community 8 - "ContaAcessoSecurityTest.java"
Cohesion: 0.18
Nodes (4): SessaoRefreshTokenRepository, Academia2026ApplicationTests, OpenApiDocumentationTest, AdministradorInicialServiceTest

### Community 9 - "ApiError"
Cohesion: 0.14
Nodes (5): ApiError, ApiExceptionHandler, RecursoDuplicadoException, RecursoEmUsoException, RecursoNaoEncontradoException

### Community 10 - "PessoaRepository"
Cohesion: 0.11
Nodes (8): AdministradorInicialService, AdministradorInicialProperties, PerfilAcesso, ADMINISTRADOR, OPERADOR, ContaAcessoRepository, PessoaRepository, ContaAcessoUserDetailsService

### Community 11 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.15
Nodes (4): AuditoriaSegurancaService, FornecedorService, EventoSegurancaRepository, FornecedorRepository

### Community 12 - "Status"
Cohesion: 0.13
Nodes (10): FornecedorRequest, FornecedorResponse, ModalidadeAtualizacaoRequest, ModalidadeRequest, PaginaResponse, PlanoAtualizacaoRequest, StatusRequest, Status (+2 more)

### Community 13 - "TipoEventoSeguranca"
Cohesion: 0.11
Nodes (15): EventoSegurancaResponse, EventoSeguranca, TipoEventoSeguranca, BLOQUEIO_TEMPORARIO_ATIVADO, CONTA_CRIADA, LOGIN_FALHA, LOGIN_RECUSADO_BLOQUEIO, LOGIN_SUCESSO (+7 more)

### Community 15 - "PlanoRepository"
Cohesion: 0.15
Nodes (4): ModalidadeRepository, PlanoRepository, ModalidadeServiceUnitTest, PlanoServiceUnitTest

### Community 19 - "MotivoRevogacaoRefreshToken"
Cohesion: 0.15
Nodes (8): MotivoRevogacaoRefreshToken, CONTA_INATIVA, EXPIRACAO_ABSOLUTA, INATIVIDADE, LOGOUT, LOGOUT_GLOBAL, REUTILIZACAO, ProtecaoAutenticacaoRepository

### Community 20 - "SessaoAutenticacaoService"
Cohesion: 0.20
Nodes (3): SessaoAutenticacaoService, TokenAcesso, TokensAutenticacao

### Community 21 - "Aluno"
Cohesion: 0.20
Nodes (3): AlunoService, Aluno, AlunoRepository

### Community 23 - "io.swagger.v3.oas.annotations.Operation"
Cohesion: 0.29
Nodes (5): PlanoController, MovimentacaoEstoqueRequest, PlanoRequest, PlanoResponse, PlanoMapper

### Community 27 - "ContaAcessoController.java"
Cohesion: 0.27
Nodes (6): ContaAcessoController, AlterarSenhaContaRequest, ContaAcessoRequest, ContaAcessoResponse, PerfisContaAcessoRequest, ContaAcessoMapper

### Community 30 - "Academia 2026"
Cohesion: 0.12
Nodes (14): Entidade de classificação, Entidade principal, Identificação, Relacionamento, Tema do projeto, Três exemplos de registros, Academia 2026, API (+6 more)

### Community 33 - "AutenticacaoController.java"
Cohesion: 0.37
Nodes (4): AutenticacaoController, LoginRequest, RefreshTokenRequest, TokenResponse

### Community 38 - "ModalidadeController"
Cohesion: 0.42
Nodes (3): ModalidadeController, ModalidadeResponse, ModalidadeMapper

### Community 43 - "Tema do projeto"
Cohesion: 0.25
Nodes (7): Correspondência com suporteos2026, Entidade de classificação, Entidade principal, Identificação, Relacionamento, Tema do projeto, Três exemplos de registros

### Community 45 - "StatusContaAcesso"
Cohesion: 0.33
Nodes (4): StatusContaAcessoRequest, StatusContaAcesso, ATIVA, BLOQUEADA

## Knowledge Gaps
- **32 isolated node(s):** `com.curso:academia2026`, `VENDEDOR`, `ESTOQUISTA`, `GERENTE`, `ADMINISTRATIVO` (+27 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 151 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **28 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Pessoa` connect `Pessoa` to `Matricula`, `ProtecaoAutenticacaoApiTest`, `CicloTokenApiTest`, `org.springframework.data.jpa.repository.JpaRepository`, `jakarta.persistence.Entity`, `schema`, `org.junit.jupiter.api.Test`, `PlanoController.java`, `ContaAcessoSecurityTest.java`, `.loadUserByUsername`, `PessoaRepository`, `org.springframework.transaction.annotation.Transactional`, `Status`, `ContaAcesso`, `Aluno`, `org.springframework.data.domain.Pageable`, `SessaoAutenticacaoService.java`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **What connects `com.curso:academia2026`, `VENDEDOR`, `ESTOQUISTA` to the rest of the system?**
  _32 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Matricula` be split into smaller, more focused modules?**
  _Cohesion score 0.05910364145658263 - nodes in this community are weakly interconnected._
- **Why does `ContaAcesso` connect `ContaAcesso` to `ProtecaoAutenticacaoApiTest`, `Pessoa`, `CicloTokenApiTest`, `jakarta.persistence.Entity`, `.loadUserByUsername`, `org.junit.jupiter.api.Test`, `ContaAcessoSecurityTest.java`, `PessoaRepository`, `StatusContaAcesso`, `SessaoRefreshToken`, `MotivoRevogacaoRefreshToken`, `SessaoAutenticacaoService`, `ContaAcessoController.java`, `SessaoAutenticacaoService.java`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **Should `Pessoa` be split into smaller, more focused modules?**
  _Cohesion score 0.05837837837837838 - nodes in this community are weakly interconnected._
- **Why does `Plano` connect `Plano` to `Matricula`, `Fornecedor`, `jakarta.persistence.Entity`, `org.springframework.data.jpa.repository.JpaRepository`, `org.junit.jupiter.api.Test`, `PlanoController.java`, `PlanoService`, `ContaAcessoSecurityTest.java`, `.adicionarPlano`, `org.springframework.transaction.annotation.Transactional`, `PlanoServiceTest`, `Status`, `Modalidade`, `PlanoRepository`, `localdate`, `io.swagger.v3.oas.annotations.Operation`, `org.springframework.data.domain.Pageable`, `PlanoTest`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **Should `SecurityConfig.java` be split into smaller, more focused modules?**
  _Cohesion score 0.05902980713033314 - nodes in this community are weakly interconnected._