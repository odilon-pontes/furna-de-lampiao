# Furna de Lampião

Sistema para gerenciamento de cavernas, setores, expedições e profissionais envolvidos nas atividades espeleológicas.

## Stack

- Java 17
- Spring Boot 3.5 (web, data-jpa, validation)
- Jakarta Persistence / Hibernate 6
- MapStruct
- PostgreSQL 15
- Maven
- Lombok
- Docker / Docker Compose

## Estrutura

```text
src/main/java/com/furnadelampiao
├── FurnaDeLampiaoApplication.java
├── config
├── controller
├── dto
├── exception
├── mapper
├── model          (entidades JPA)
│   └── enums
├── repository     (Spring Data JPA)
└── service
src/main/resources/application.yml
```
## Diagrama de classes
![SystemClassDiagram](docs/SystemClassDiagram.svg)

## Executar
```bash
make db-up
mvn spring-boot:run
```

## Docker
desenvolvimento
```bash
make db-up
```
```bash
make db-down
```

## Dados iniciais e autenticação

Com o banco no ar e a aplicação iniciada ao menos uma vez (o Hibernate cria as
tabelas), carregue os dados de demonstração:

```bash
make seed
```

O seed é idempotente e cria um usuário por perfil. **Credenciais apenas de
demonstração:**

| Usuário       | Senha            | Perfil          | Permissões                                              |
|---------------|------------------|-----------------|---------------------------------------------------------|
| `admin`       | `admin123`       | `ADMINISTRADOR` | GET, POST, PUT e DELETE; único acesso a `/api/usuarios` |
| `pesquisador` | `pesquisador123` | `PESQUISADOR`   | GET, POST, PUT e DELETE (exceto `/api/usuarios`)        |
| `consulta`    | `consulta123`    | `CONSULTA`      | somente GET                                             |

Reaplicar o seed redefine a senha e o estado desses três usuários.

### Login

```bash
curl -X POST localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","senha":"admin123"}'
```

A resposta traz `accessToken`, `tokenType` (`Bearer`) e `expiresIn` (segundos).
Envie o token nas demais requisições:

```bash
curl localhost:8080/api/usuarios -H "Authorization: Bearer <accessToken>"
```

A chave de assinatura do JWT vem de `JWT_SECRET` (mínimo 32 caracteres) e a
validade de `JWT_EXPIRATION_SECONDS` (padrão 3600). Há valores padrão só para
desenvolvimento.


