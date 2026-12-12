# Backend — Biblioteca / Blumenau

API Spring Boot + MySQL para CRUD de acervo. Consulte o [README principal](../README.md).

## Comandos

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
.\mvnw.cmd -DskipTests compile
```

Requer JDK 21 e variáveis `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`; `SERVER_PORT` opcional (padrão 8083).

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

Requer Docker daemon. Banco `mysql:3306`, porta host `3308`; backend porta `8083`.
