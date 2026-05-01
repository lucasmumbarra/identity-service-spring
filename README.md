# identity-service

Microserviço de identidade em **Java 21** usando **Spring Boot** (Gradle) com **Arquitetura Hexagonal**, **Flyway (PostgreSQL)**, **Spring Security (JWT)** e **Virtual Threads**.

## Stack

- Java 21
- Spring Boot 4.x
- Gradle Wrapper
- PostgreSQL + Flyway (`src/main/resources/db/migration`)
- Swagger/OpenAPI (springdoc)
- JWT (Bearer) + checagem de roles
- Criptografia de PII: AES-256-GCM + hash determinístico via HMAC-SHA256 (base64url)

## Requisitos

- JDK 21
- Docker (opcional, para PostgreSQL)

## Subir dependências (PostgreSQL)

```bash
docker compose up -d
```

## Build / Test

```bash
./gradlew.bat clean test
```

## Executar

```bash
./gradlew.bat bootRun
```

## Swagger

- Swagger UI: `http://localhost:3000/swagger-ui.html`
- Habilitar/desabilitar via env: `SWAGGER_ENABLED=true|false`

## Rotas

CRUD (UUID):

- `GET/POST /roles`, `GET/PATCH/DELETE /roles/:uuid`
- `GET/POST /companies`, `GET/PATCH/DELETE /companies/:uuid`
- `GET/POST /users`, `GET/PATCH/DELETE /users/:uuid`
- `GET/POST /teachers`, `GET/PATCH/DELETE /teachers/:uuid`

Autenticação:

- `POST /auth/login`
- `POST /auth/bootstrap/super-admin` (header `x-bootstrap-token`)

## Configuração (YAML)

- `src/main/resources/application.yml`
- Variáveis principais:
  - `JWT_SECRET`, `JWT_EXPIRES_IN`
  - `DATA_ENCRYPTION_KEY`, `DATA_ENCRYPTION_HMAC_KEY`
  - `BOOTSTRAP_TOKEN`
  - `SWAGGER_ENABLED`

Conexão com o banco (via `spring.datasource.*`):

- `SPRING_DATASOURCE_URL` (JDBC, ex.: `jdbc:postgresql://localhost:5432/schooldev`)
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

## Migrations (Flyway)

- `V1__init.sql`: schema inicial
- `V2__seed_roles.sql`: seed de roles iniciais

