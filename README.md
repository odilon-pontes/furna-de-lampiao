# Furna de Lampião

API REST do sistema de expedições científicas subterrâneas (Projeto Turmalina PB, etapa 2),
da disciplina Programação para a Web 3 (IFPB). Gerencia cavernas, setores, expedições e
planos de segurança, com autenticação JWT e perfis de acesso.

- Relatório técnico (SQL do Criteria, mecanismo JWT, decisões de DTO): [`docs/RELATORIO.md`](docs/RELATORIO.md)
- Modelagem e persistência da etapa 1: [`docs/README.md`](docs/README.md) (documento histórico, ver aviso no relatório)

## Stack

- Java 17, Spring Boot 3.5 (web, data-jpa, validation, security, oauth2-resource-server)
- Hibernate 6, PostgreSQL 15
- MapStruct, Lombok
- springdoc-openapi (Swagger UI)
- Maven, Docker Compose

## Pré-requisitos

- JDK 17
- Maven 3.9+
- Docker e Docker Compose
- `make` (opcional; os comandos equivalentes estão abaixo)

## 1. Configurar as variáveis

Copie o exemplo e preencha:

```bash
cp .env.example .env
```

| Variável                 | Obrigatória | Descrição                                                                 |
|--------------------------|-------------|---------------------------------------------------------------------------|
| `DB_NAME`                | sim         | Nome do banco. Use `furna_db` (é o que o `DB_URL` e o `make seed` esperam) |
| `DB_USER`                | sim         | Usuário do PostgreSQL. O `make seed` usa `postgres`                        |
| `DB_PASSWORD`            | sim         | Senha do PostgreSQL                                                        |
| `DB_URL`                 | sim         | `jdbc:postgresql://localhost:5432/furna_db`                                |
| `PGADMIN_DEFAULT_EMAIL`  | sim         | Login do pgAdmin (http://localhost:8081)                                   |
| `PGADMIN_DEFAULT_PASSWORD` | sim       | Senha do pgAdmin                                                           |
| `JWT_SECRET`             | não*        | Chave de assinatura do JWT, mínimo 32 caracteres                           |
| `JWT_EXPIRATION_SECONDS` | não         | Validade do token em segundos (padrão 3600)                                |
| `TEST_DB_URL`            | não         | Banco dos testes (padrão `jdbc:postgresql://localhost:5432/furna_test_db`) |

\* Há um valor padrão no `application.yml`, **somente para desenvolvimento**. Defina `JWT_SECRET`
em qualquer ambiente que não seja a sua máquina. O arquivo `.env` está no `.gitignore`: nunca versione senhas reais.

## 2. Subir o banco

```bash
make db-up        # docker compose up -d (PostgreSQL 15 + pgAdmin)
```

O script `scripts/init.sql` cria também o banco `furna_test_db`, usado pelos testes.
Para apagar tudo e recomeçar do zero: `make db-down` (remove o volume).

## 3. Executar a aplicação

```bash
make run          # ou: mvn spring-boot:run
```

A API sobe em `http://localhost:8080`. Na primeira execução o Hibernate cria as tabelas
(`ddl-auto: update`).

## 4. Carregar os dados de demonstração

Com a aplicação iniciada **ao menos uma vez** (para as tabelas existirem):

```bash
make seed
```

O seed é idempotente (reaplicar não duplica dados) e cobre os cenários pedidos:
15 expedições em todas as situações (`PLANEJADA`, `AUTORIZADA`, `EM_ANDAMENTO`, `CONCLUIDA`,
`CANCELADA`), cavernas e setores variados, expedições com e sem participantes, uma expedição
sem setores, autorizações, relatórios, coletas e um usuário por perfil.
Assim, os filtros retornam zero, um ou vários resultados.

> **Windows / PowerShell:** o operador `<` não funciona no PowerShell. Use
> `cmd /c "docker compose exec -T postgres psql -U postgres -d furna_db < scripts/seed.sql"`
> ou `Get-Content scripts/seed.sql -Raw | docker compose exec -T postgres psql -U postgres -d furna_db`.

### Banco criado antes da mudança `@Lob` -> `bytea`

Se a requisição falhar com `column "mapa_rota" is of type oid but expression is of type bytea`,
o banco é antigo e o `ddl-auto: update` não altera o tipo de colunas existentes. Aplique **antes do seed**:

```bash
docker compose exec -T postgres psql -v ON_ERROR_STOP=1 -U postgres -d furna_db < scripts/migrate-lob-to-bytea.sql
```

Rode a migração uma única vez e só em banco antigo: num banco já em `bytea`, ela falha.
Em desenvolvimento é mais simples recriar tudo (`make db-down && make db-up`, subir a app e `make seed`).

## 5. Credenciais de demonstração

Apenas para demonstração. O seed redefine a senha e o estado desses usuários a cada execução.

| Usuário       | Senha            | Perfil          | Permissões                                              |
|---------------|------------------|-----------------|---------------------------------------------------------|
| `admin`       | `admin123`       | `ADMINISTRADOR` | GET, POST, PUT e DELETE; único acesso a `/api/usuarios` |
| `pesquisador` | `pesquisador123` | `PESQUISADOR`   | GET, POST, PUT e DELETE (exceto `/api/usuarios`)        |
| `consulta`    | `consulta123`    | `CONSULTA`      | somente GET                                             |

### Login

```bash
curl -X POST localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","senha":"admin123"}'
```

A resposta traz `accessToken`, `tokenType` (`Bearer`) e `expiresIn` (segundos). Use o token:

```bash
curl localhost:8080/api/cavernas -H "Authorization: Bearer <accessToken>"
```

## 6. Swagger UI e OpenAPI

| Recurso        | URL                                      |
|----------------|------------------------------------------|
| Swagger UI     | http://localhost:8080/swagger-ui.html    |
| OpenAPI (JSON) | http://localhost:8080/v3/api-docs        |

Para testar pela Swagger UI: execute `POST /api/auth/login`, copie o `accessToken`, clique em
**Authorize** e cole o token **sem** o prefixo `Bearer`. A autorização é mantida entre recargas
(`persist-authorization`).

## 7. Coleção do Postman

Importe o arquivo da coleção no Postman (**Import** > selecione o arquivo em
`postman/furna-de-lampiao.postman_collection.json`). Se houver um arquivo de ambiente, importe-o
também e selecione-o no canto superior direito. Rode primeiro a requisição de login, que guarda o
token usado pelas demais.

## 8. Endpoints

| Método | URI                                    | Perfil mínimo            | Observação                                            |
|--------|----------------------------------------|--------------------------|-------------------------------------------------------|
| POST   | `/api/auth/login`                      | público                  | emite o JWT                                           |
| GET    | `/api/cavernas`                        | CONSULTA                 | paginado; filtros `uf` e `municipio`                  |
| GET    | `/api/cavernas/{id}`                   | CONSULTA                 | 404 se não existir                                    |
| POST   | `/api/cavernas`                        | PESQUISADOR              | 201 + `Location`                                      |
| PUT    | `/api/cavernas/{id}`                   | PESQUISADOR              |                                                       |
| DELETE | `/api/cavernas/{id}`                   | PESQUISADOR              | 409 se houver expedições                              |
| GET    | `/api/expedicoes`                      | CONSULTA                 | lista completa                                        |
| GET    | `/api/expedicoes/{id}`                 | CONSULTA                 | 404 se não existir                                    |
| POST   | `/api/expedicoes`                      | PESQUISADOR              | 201 + `Location`; o plano de segurança vai no corpo   |
| POST   | `/api/expedicoes/filtrar`              | PESQUISADOR (ver relatório) | busca dinâmica com Criteria API, paginada          |
| PUT    | `/api/expedicoes/{id}`                 | PESQUISADOR              |                                                       |
| DELETE | `/api/expedicoes/{id}`                 | PESQUISADOR              | 409 se houver vínculos                                |
| PUT    | `/api/planos-seguranca/{id}/mapa-rota` | PESQUISADOR              | upload `multipart/form-data` (campo `arquivo`)        |
| GET    | `/api/planos-seguranca/{id}/mapa-rota` | CONSULTA                 | download do arquivo                                   |
| *      | `/api/usuarios/**`                     | ADMINISTRADOR            | CRUD de usuários e perfis                             |

Exemplo da busca com filtros (todos opcionais, combinados com AND):

```bash
curl -X POST "localhost:8080/api/expedicoes/filtrar?page=0&size=10&sort=inicioPrevisto,desc" \
  -H "Authorization: Bearer <accessToken>" -H "Content-Type: application/json" \
  -d '{
        "situacao": "PLANEJADA",
        "inicio": "2026-11-01T00:00:00",
        "termino": "2027-03-01T00:00:00",
        "caverna": { "uf": "SP" },
        "orcamentoMinimo": 10000,
        "setor": { "dificuldade": "ALTO" }
      }'
```

Corpo `{}` devolve todas as expedições. Campos de ordenação aceitos:
`id`, `situacao`, `inicioPrevisto`, `terminoPrevisto`, `orcamentoAprovado`.

## 9. Formato padrão de erro

Todas as falhas (inclusive 401 e 403) devolvem o mesmo JSON, sem stack trace:

```json
{
  "timestamp": "2026-12-01T15:51:44.372Z",
  "status": 400,
  "message": "Dados da requisição inválidos.",
  "path": "/api/expedicoes",
  "fieldErrors": [ { "field": "codigo", "message": "O código é obrigatório" } ]
}
```

## 10. Testes

```bash
make test         # mvn test
```

Os testes de repositório e de segurança exigem o PostgreSQL do `docker-compose` no ar
(banco `furna_test_db`, criado pelo `init.sql`).

## Estrutura

```text
src/main/java/com/furnadelampiao
├── config         (segurança, JWT, OpenAPI)
├── controller     (camada HTTP)
├── dto            (contratos de entrada e saída)
├── exception      (exceções de negócio e @RestControllerAdvice)
├── mapper         (entidade <-> DTO)
├── model          (entidades JPA e enums)
├── repository     (Spring Data JPA + fragmento Criteria em repository/expedicao)
├── security       (usuário, perfis, JWT, handlers 401/403)
└── service        (regras de negócio e transações)
scripts/           (init.sql, seed.sql, migrate-lob-to-bytea.sql)
docs/              (RELATORIO.md, modelagem da etapa 1, diagrama de classes)
```

## Diagrama de classes

![SystemClassDiagram](docs/SystemClassDiagram.svg)