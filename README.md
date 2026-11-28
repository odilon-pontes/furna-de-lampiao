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


