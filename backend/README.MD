# Backend — Biblioteca / Blumenau

API Spring Boot + MySQL para CRUD de acervo. Consulte o [README principal](../README.md).

## Comandos

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
.\mvnw.cmd -DskipTests compile
```

Requer JDK 21 e variáveis `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`; `SERVER_PORT` opcional (padrão 8083).

> No Spring Boot 4 o Flyway só é auto-configurado se `spring-boot-starter-flyway` estiver no classpath. O `pom.xml` já inclui esse starter e `flyway-mysql`.

## Endpoints

```http
GET    /api/biblioteca
GET    /api/biblioteca/{id}
POST   /api/biblioteca
PUT    /api/biblioteca/{id}
DELETE /api/biblioteca/{id}
```

`GET` lista aceita `page`, `size`, `sort`, `q`, `categoria`. Flyway `V1__create_livros.sql`; `spring.jpa.hibernate.ddl-auto=validate`.

## Docker Compose

```powershell
docker compose --env-file ../.env up -d --build
```

Requer Docker daemon. Banco `mysql:3306`, porta host `3308`; backend na porta publicada `BACKEND_PORT` (internamente `8083`). O `.env` da raiz define usuário/senha da aplicação e senha root separada.

Se a `8083` estiver ocupada, use por exemplo:

```dotenv
BACKEND_PORT=8084
FRONTEND_PORT=4201
```

```powershell
docker compose --env-file ../.env up -d --build
docker compose --env-file ../.env ps
```

Não use `--remove-orphans` neste projeto sem revisar: o nome do projeto Compose é derivado da pasta `backend` e pode coincidir com outro projeto.
