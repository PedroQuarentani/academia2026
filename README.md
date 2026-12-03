# Academia 2026

API didática de **planos de academia** (modalidades, duração e mensalidade), no padrão do curso [suporteos2026](https://github.com/jeffersonarpasserini/suporteos2026), com paridade das aulas **08–17**.

Tema documentado em [docs/academia.md](docs/academia.md).

## Correspondência

| Referência | Academia |
|---|---|
| `GrupoProduto` | `Modalidade` |
| `Produto` | `Plano` (`codigo`, `duracaoMeses`, `mensalidade`) |
| `Cliente` | `Aluno` |
| `Colaborador` | `Instrutor` |
| `Venda` | `Matricula` |
| `Fornecedor` | `Fornecedor` (opcional) |

## Executando no IntelliJ

1. JDK **21**.
2. Abra `/home/pedro/Desktop/Estudos/academia2026`.
3. `.env` na raiz (senhas só aí, não versionadas).
4. Postgres Docker na porta **5434**:

```bash
docker compose up -d
```

5. Run → **Academia (dev)** → ▶ (profile `dev`).

### Conferir

- Health: http://localhost:8080/api/health → `OK` (pare outros apps na 8080 se preciso)
- Swagger: http://localhost:8080/swagger-ui.html
- Login: `INITIAL_ADMIN_LOGIN` / `INITIAL_ADMIN_PASSWORD` do `.env`

## pgAdmin

Servidor **Academia 2026 (Docker)** → `localhost:5434`, user `academia_app`, DB `academia_dev`.  
Senha = `DB_DEV_PASSWORD` do `.env`.

## API

- `/api/modalidades`, `/api/planos`, `/api/fornecedores`
- `/api/pessoas`, `/api/alunos`, `/api/instrutores`, `/api/matriculas`
- `/api/autenticacao`, `/api/contas-acesso`, `/api/auditoria-seguranca`

## Testes

```bash
./mvnw test
./mvnw clean verify
```

## Tags

```text
aula-08-crud-paginacao
aula-09-openapi
aula-10-matriculas
aula-11-concorrencia
aula-12-autenticacao-http-basic
aula-13-jwt
aula-14-autorizacao
aula-15-testes-cobertura
aula-16-refresh-token
aula-17-auditoria-seguranca
```
