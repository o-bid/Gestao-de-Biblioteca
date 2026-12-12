# Backend — Biblioteca / Blumenau

API Spring Boot + MySQL para acervo, leitores e circulação (empréstimo/devolução). Consulte o [README principal](../README.md).

## Comandos

```powershell
.\mvnw.cmd test
.\mvnw.cmd -Dtest="BibliotecaServiceTest,LeitorServiceTest,EmprestimoServiceTest" test
.\mvnw.cmd spring-boot:run
.\mvnw.cmd -DskipTests compile
```

Requer JDK 21 e variáveis `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`; `SERVER_PORT` opcional (padrão 8083).

> No Spring Boot 4 o Flyway só é auto-configurado se `spring-boot-starter-flyway` estiver no classpath. O `pom.xml` já inclui esse starter e `flyway-mysql`.

## Endpoints

```http
# Livros
GET    /api/biblioteca
GET    /api/biblioteca/{id}
POST   /api/biblioteca
PUT    /api/biblioteca/{id}
DELETE /api/biblioteca/{id}

# Leitores
GET    /api/leitores
GET    /api/leitores/{id}
POST   /api/leitores
PUT    /api/leitores/{id}
DELETE /api/leitores/{id}

# Empréstimos
GET    /api/emprestimos
GET    /api/emprestimos/{id}
POST   /api/emprestimos
POST   /api/emprestimos/{id}/devolucao
```

As listagens aceitam `page`, `size`, `sort` e `q`. Livros aceitam `categoria`; leitores, `ativo`; empréstimos, `status`. Flyway `V1__create_livros.sql` e `V2__create_leitores_e_emprestimos.sql`; `spring.jpa.hibernate.ddl-auto=validate`.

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
