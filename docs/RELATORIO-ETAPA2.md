# PROJETO TURMALINA PB — ETAPA 2
## Desenvolvimento de uma API REST

**Instituição:** Instituto Federal da Paraíba (IFPB)  
**Disciplina:** Programação para a Web 3  
**Professor:** Frederico C. G. Pereira

**Integrantes:**
- Odilon Pontes
- Matheus Yan

**Projeto:** Furna de Lampião


---

# 1. Introdução

Este relatório apresenta o desenvolvimento da segunda etapa do Projeto Turmalina PB, cujo objetivo é implementar uma API REST para gerenciamento de informações relacionadas a cavernas e expedições.

O sistema desenvolvido, denominado **Furna de Lampião**, foi construído utilizando Java e Spring Boot, seguindo uma arquitetura em camadas. A aplicação disponibiliza operações de criação, consulta, atualização e remoção de registros, além de mecanismos de autenticação e autorização por meio de tokens JWT.

Também foram implementados recursos de filtragem dinâmica utilizando a Criteria API, validação de dados, tratamento global de exceções e documentação dos endpoints com Swagger/OpenAPI.

# 2. Objetivos

## 2.1. Objetivo geral

Desenvolver uma API REST para gerenciamento de cavernas e expedições, aplicando os conceitos de desenvolvimento de aplicações web, persistência de dados, segurança e organização arquitetural estudados na disciplina.

## 2.2. Objetivos específicos

- Implementar operações CRUD para as entidades Caverna e Expedição.
- Organizar a aplicação utilizando arquitetura em camadas.
- Utilizar Spring Data JPA para persistência de dados.
- Implementar consultas dinâmicas com a Criteria API.
- Utilizar DTOs para transferência de dados entre as camadas.
- Implementar validação de entradas.
- Centralizar o tratamento de exceções.
- Implementar autenticação e autorização utilizando JWT.
- Disponibilizar documentação dos endpoints por meio do Swagger.
- Testar as funcionalidades da API utilizando Postman.

# 3. Tecnologias utilizadas

As principais tecnologias e bibliotecas utilizadas no desenvolvimento foram:

| Tecnologia | Finalidade |
|---|---|
| Java 17 | Linguagem de programação |
| Spring Boot 3.5.16 | Framework principal |
| Spring Web | Desenvolvimento dos endpoints REST |
| Spring Data JPA | Persistência e acesso aos dados |
| Hibernate | Implementação do ORM |
| PostgreSQL | Sistema gerenciador de banco de dados |
| Spring Security | Segurança da aplicação |
| JWT | Autenticação baseada em tokens |
| Jakarta Validation | Validação dos dados de entrada |
| MapStruct | Mapeamento entre entidades e DTOs |
| Lombok | Redução de código repetitivo |
| Swagger/OpenAPI | Documentação da API |
| Postman | Testes dos endpoints |
| Maven | Gerenciamento de dependências e build |

# 4. Arquitetura da aplicação

A aplicação foi organizada utilizando uma arquitetura em camadas, separando as responsabilidades de cada componente.

A estrutura principal do projeto está organizada nos seguintes pacotes:

- `config`: configurações gerais da aplicação.
- `controller`: disponibiliza os endpoints HTTP.
- `dto`: contém os objetos utilizados na transferência de dados.
- `exception`: reúne as exceções e o tratamento global de erros.
- `mapper`: realiza a conversão entre entidades e DTOs.
- `model`: contém as entidades do domínio.
- `repository`: realiza o acesso e a persistência dos dados.
- `security`: contém as configurações e componentes relacionados à segurança.
- `service`: concentra as regras de negócio.

## 4.1. Responsabilidade das camadas

### Controller

Responsável por receber as requisições HTTP, validar os dados de entrada e encaminhar as operações para a camada de serviço.

### Service

Responsável por executar as regras de negócio, coordenar operações e intermediar a comunicação entre os controllers e os repositories.

### Repository

Responsável pelo acesso ao banco de dados, utilizando os recursos do Spring Data JPA e implementações personalizadas quando necessário.

### Model

Contém as entidades que representam os dados persistidos no banco de dados.

### DTO e Mapper

Os DTOs são utilizados para definir os dados recebidos e enviados pela API, evitando a exposição direta das entidades. Os mappers realizam a conversão entre esses objetos e as entidades do domínio.

# 5. Implementação dos CRUDs

Foram implementados dois CRUDs principais: Caverna e Expedição.

## 5.1. CRUD de Caverna

O recurso de cavernas permite cadastrar, consultar, atualizar e excluir informações sobre as cavernas registradas no sistema.

| Método HTTP | Endpoint | Descrição |
|---|---|---|
| POST | `/api/cavernas` | Cadastra uma caverna |
| GET | `/api/cavernas` | Lista cavernas, com paginação e filtros |
| GET | `/api/cavernas/{id}` | Consulta uma caverna pelo identificador |
| PUT | `/api/cavernas/{id}` | Atualiza uma caverna |
| DELETE | `/api/cavernas/{id}` | Remove uma caverna |

A listagem permite utilizar paginação e filtros opcionais, como unidade federativa (`uf`) e município.

Na criação, a API recebe os dados por meio de um DTO, realiza a validação e retorna o status HTTP `201 Created`, acompanhado da localização do recurso criado no cabeçalho `Location`.

Na remoção, é retornado o status `204 No Content` quando a operação é realizada com sucesso.

## 5.2. CRUD de Expedição

O recurso de expedições permite gerenciar as expedições realizadas ou planejadas no sistema.

| Método HTTP | Endpoint | Descrição |
|---|---|---|
| POST | `/api/expedicoes` | Cadastra uma expedição |
| GET | `/api/expedicoes` | Lista expedições com filtros e paginação |
| GET | `/api/expedicoes/{id}` | Consulta uma expedição pelo identificador |
| PUT | `/api/expedicoes/{id}` | Atualiza uma expedição |
| DELETE | `/api/expedicoes/{id}` | Remove uma expedição |

A listagem de expedições possui filtros opcionais que permitem restringir os resultados de acordo com diferentes características, como situação, período, orçamento, caverna, participantes e setores.

Assim como no CRUD de cavernas, a criação retorna `201 Created` e a exclusão retorna `204 No Content` quando executada com sucesso.

# 6. Persistência de dados

A persistência foi implementada utilizando Spring Data JPA, com o PostgreSQL como banco de dados relacional.

O mapeamento objeto-relacional permite representar as entidades do domínio Java em tabelas do banco de dados, utilizando os recursos do Hibernate.

Os repositórios utilizam as abstrações disponibilizadas pelo Spring Data JPA para realizar operações de persistência e consulta.

Além dos métodos convencionais, foi implementada uma consulta personalizada para o recurso de expedições, utilizando a Criteria API.

# 7. Consultas dinâmicas com Criteria API

Um dos requisitos implementados foi a utilização da Criteria API para construir consultas dinâmicas.

A implementação está organizada por meio das classes `ExpedicaoRepositoryCustom` e `ExpedicaoRepositoryImpl`.

A Criteria API permite construir consultas de maneira programática, possibilitando adicionar condições conforme os parâmetros recebidos pela requisição.

## 7.1. Filtros implementados

A consulta de expedições permite combinar diferentes filtros opcionais:

- Situação da expedição.
- Período de início e término.
- Orçamento mínimo e máximo.
- Identificador, nome ou unidade federativa da caverna.
- Identificador ou nome de participantes.
- Identificador ou dificuldade de setores.

Os filtros são adicionados dinamicamente à consulta, permitindo que o usuário utilize apenas os critérios desejados.

## 7.2. Funcionamento da consulta

A implementação utiliza os seguintes componentes da Criteria API:

- `CriteriaBuilder`: responsável por construir os elementos da consulta.
- `CriteriaQuery`: representa a consulta que será executada.
- `Root`: representa a entidade principal consultada.
- `Predicate`: representa as condições utilizadas nos filtros.
- `TypedQuery`: permite executar a consulta com o tipo de retorno esperado.

As condições são armazenadas e combinadas utilizando o operador lógico `AND`, de modo que os resultados atendam simultaneamente aos filtros informados.

Também são utilizadas operações de junção com a entidade Caverna e subconsultas correlacionadas com `EXISTS` para verificar informações relacionadas a participantes e setores.

A utilização de `EXISTS` evita a multiplicação de registros que poderia ocorrer com junções diretas em relacionamentos de coleção.

## 7.3. Ordenação e paginação

A consulta permite ordenar os resultados por campos previamente autorizados:

- Identificador.
- Situação.
- Data prevista de início.
- Data prevista de término.
- Orçamento aprovado.

Também é utilizado o identificador como critério adicional de ordenação, garantindo maior estabilidade na apresentação dos resultados.

A paginação é realizada por meio dos parâmetros de limite e deslocamento da consulta, retornando os resultados em um objeto `Page`.

Além da consulta dos registros, é executada uma consulta de contagem para determinar a quantidade total de resultados correspondentes aos filtros.

## 7.4. SQL gerado

A Criteria API constrói a consulta dinamicamente de acordo com os parâmetros recebidos. O Hibernate transforma essa estrutura em SQL para execução no PostgreSQL.

De maneira conceitual, a consulta possui a seguinte estrutura:

```sql
SELECT e.*
FROM expedicao e
JOIN caverna c ON c.id = e.caverna_id
WHERE
    -- Condições adicionadas conforme os filtros informados
    -- Verificação de situação
    -- Verificação de período
    -- Verificação de orçamento
    -- Verificação de caverna
    -- Subconsultas para participantes e setores
ORDER BY e.id ASC
LIMIT :limite
OFFSET :deslocamento;
```

**Observação:** o trecho acima representa a estrutura conceitual da consulta. Não corresponde a uma captura literal do SQL produzido pelo Hibernate durante a execução.

# 8. DTOs e validação

Foram utilizados Data Transfer Objects (DTOs) para controlar os dados recebidos e enviados pela API.

Essa abordagem permite separar a representação dos dados expostos nos endpoints da estrutura interna das entidades persistidas.

Entre os DTOs implementados estão:

- `CavernaCreateRequest`
- `CavernaUpdateRequest`
- `CavernaResponse`
- `CavernaResumoResponse`
- DTOs de criação e atualização de expedições.
- DTOs de resposta e detalhamento de expedições.

A validação dos dados recebidos é realizada utilizando Jakarta Validation, com a anotação `@Valid` nos parâmetros dos controllers.

O MapStruct é utilizado para realizar o mapeamento entre entidades e DTOs, reduzindo a necessidade de conversões manuais.

# 9. Tratamento global de exceções

O tratamento de erros foi centralizado para manter um padrão de resposta nas situações em que ocorre alguma falha durante a execução das requisições.

A implementação utiliza `@RestControllerAdvice` e manipuladores específicos para diferentes tipos de exceções.

Entre os casos tratados estão:

| Situação | Código HTTP |
|---|---|
| Registro não encontrado | 404 Not Found |
| Conflito de dados | 409 Conflict |
| Dados inválidos | 400 Bad Request |
| Violação de integridade | 409 Conflict |
| Arquivo muito grande | 413 Payload Too Large |
| Usuário não autenticado | 401 Unauthorized |
| Usuário sem permissão | 403 Forbidden |

As respostas de erro utilizam uma estrutura padronizada contendo informações como:

- Data e horário do erro.
- Código HTTP.
- Mensagem.
- Caminho da requisição.
- Erros específicos de campos, quando aplicável.

Essa abordagem facilita a identificação e o tratamento de erros tanto durante o desenvolvimento quanto pelos clientes que consomem a API.

# 10. Segurança e autenticação JWT

A segurança da aplicação foi implementada utilizando Spring Security e JSON Web Tokens (JWT).

O processo de autenticação é realizado por meio do endpoint:

`POST /api/auth/login`

Após o envio das credenciais válidas, a aplicação gera um token JWT que pode ser utilizado nas requisições posteriores.

A configuração utiliza autenticação stateless, ou seja, não depende da manutenção de uma sessão tradicional no servidor.

O token contém informações como:

- Identificador do usuário.
- Emissor do token.
- Data de emissão.
- Data de expiração.
- Perfis associados ao usuário.

A autorização é realizada de acordo com os perfis definidos na aplicação.

## 10.1. Controle de acesso

A aplicação diferencia as permissões de acordo com os perfis dos usuários.

Entre as regras implementadas estão:

- Os endpoints de autenticação são públicos.
- Os endpoints de documentação da API são públicos.
- O gerenciamento de usuários é restrito ao perfil de administrador.
- Consultas podem ser realizadas por usuários com os perfis autorizados.
- Operações de escrita são permitidas aos perfis de pesquisador e administrador.

As requisições protegidas devem enviar o token no cabeçalho HTTP:

```http
Authorization: Bearer <token>
```

Dessa maneira, o Spring Security valida o token e verifica as permissões necessárias antes de permitir o acesso ao recurso solicitado.

# 11. Documentação da API

A documentação dos endpoints foi implementada utilizando Swagger/OpenAPI, por meio da biblioteca Springdoc OpenAPI.

Foi configurada a identificação da API como **Furna de Lampião**, com versão `1.0`.

A documentação também possui configuração de autenticação Bearer JWT, permitindo informar um token e realizar requisições aos endpoints protegidos diretamente pela interface do Swagger.

A documentação pode ser acessada por meio dos caminhos disponibilizados pelo Springdoc:

- `/swagger-ui.html`
- `/v3/api-docs`

# 12. Testes da aplicação

Os testes foram realizados para verificar o funcionamento das funcionalidades implementadas.

De acordo com os testes executados durante o desenvolvimento, os testes automatizados foram concluídos com sucesso.

Também foi utilizada uma coleção do Postman para testar os endpoints da API.

## 12.1. Testes com Postman

A coleção foi organizada em grupos de requisições:

- Cavernas.
- Login.
- Expedições.
- Usuários.

Foram preparadas requisições para operações de criação, consulta, atualização e remoção, além da autenticação.

O processo de autenticação permite obter um token JWT, utilizado nas requisições que exigem autorização.

A coleção contempla exemplos de requisições para os recursos de cavernas e expedições, além de operações relacionadas ao gerenciamento de usuários.

**Observação:** a coleção exportada contém as requisições configuradas, mas não apresenta respostas salvas. Portanto, os resultados individuais das requisições devem ser demonstrados por meio de capturas de tela do Postman, caso sejam exigidos como evidência.

# 13. Considerações finais

O desenvolvimento da segunda etapa do Projeto Turmalina PB permitiu aplicar conhecimentos relacionados à construção de APIs REST utilizando Java e Spring Boot.

A implementação dos CRUDs de Caverna e Expedição possibilitou trabalhar com operações HTTP, persistência de dados e organização da aplicação em camadas.

A utilização da Criteria API permitiu desenvolver consultas dinâmicas com múltiplos filtros opcionais, enquanto os DTOs e o MapStruct contribuíram para separar os dados expostos pela API das entidades internas do sistema.

Além disso, a implementação de autenticação JWT, controle de acesso por perfis e tratamento global de exceções contribuiu para a segurança e a padronização das respostas da aplicação.

Por fim, a utilização do Swagger e do Postman auxiliou na documentação e nos testes dos endpoints.

Dessa forma, o projeto reúne os principais requisitos técnicos propostos para esta etapa, aplicando conceitos importantes para o desenvolvimento de aplicações web com arquitetura organizada, persistência relacional e mecanismos de segurança.

# 14. Referências

- SPRING. **Spring Boot Documentation**. Disponível em: https://docs.spring.io/spring-boot/
- SPRING. **Spring Data JPA**. Disponível em: https://docs.spring.io/spring-data/jpa/
- SPRING. **Spring Security**. Disponível em: https://docs.spring.io/spring-security/
- HIBERNATE. **Hibernate ORM Documentation**. Disponível em: https://hibernate.org/orm/documentation/
- POSTGRESQL. **PostgreSQL Documentation**. Disponível em: https://www.postgresql.org/docs/
- MAPSTRUCT. **MapStruct Reference Guide**. Disponível em: https://mapstruct.org/documentation/stable/reference/html/
- SPRINGDOC. **Springdoc OpenAPI**. Disponível em: https://springdoc.org/