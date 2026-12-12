# 📚 Sistema de Gerenciamento de Biblioteca

Aplicação full-stack para gerenciamento de acervo, com **Spring Boot + Java + MySQL** no backend e **Angular** no frontend.

## O que está implementado

### Backend
- API REST `/api/biblioteca`.
- CRUD de livros: criar, listar, buscar, atualizar e remover.
- Paginação, ordenação, busca por título/autor/ISBN/editora/categoria e filtro por categoria.
- Validação de entrada com Jakarta Validation.
- DTOs separados da entidade; mapeamento; service transacional; repository JPA.
- `ProblemDetail`, erros `400`, `404`, `409`, tratamento de validação, integridade e concorrência.
- Regras de quantidade: exemplares disponíveis não ficam negativos; redução total preserva exemplares já emprestados; disponibilidade não pode exceder total; ISBN normalizado e único quando informado.
- Controle de concorrência `@Version`; `open-in-view=false`.
- Migration **Flyway** `V1__create_livros.sql`, schema `livros`, `InnoDB`, `utf8mb4`, índices e constraints.
- **Optimistic locking** no banco/app; conflitos retornam `409`.
- CORS configurável por `CORS_ALLOWED_ORIGINS`.

### Frontend
- Angular standalone + lazy loading + reactive forms + signals.
- Lista responsiva com busca, categoria, paginação, editar, remover e confirmação.
- Formulário de criação/edição com validação, mensagens, loading/error, cancelar e acessibilidade básica.
- Service HTTP `/api/biblioteca`; proxy local `/api` → `http://localhost:8083` por padrão, configurável por `BACKEND_PORT`.
- Docker multi-stage + Nginx; SPA fallback `/index.html`; proxy `/api/` → backend.
- App shell, navegação, tema claro/escuro baseado em `prefers-color-scheme`, `pt-BR`.

## Tecnologias verificadas

- **Java 21**
- **Spring Boot 4.1.1**, Spring MVC, Spring Data JPA, Validation, Flyway
- **MySQL 8.4**
- **Maven**
- **Angular 22.2**, TypeScript 6, RxJS, Vitest
- **Node 22/24 + npm**; imagem Docker usa Node 22
- **Docker Compose** (opcional; requer Docker daemon)

> Os READMEs gerados antigos que citam Java 17, Spring Boot 3, Angular 17 ou pasta `frontend/biblioteca` não correspondem à configuração atual. O app ativo é `frontend/`; `frontend/biblioteca/`, se existir, é scaffold separado e não deve ser apagado sem confirmar que não contém trabalho.

## Estrutura

```text
Gerenciamento-de-Biblioteca-backend/
├── backend/
│   ├── src/main/java/com/gerenciamento/biblioteca/blumenau/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── exception/
│   │   ├── mapper/
│   │   ├── model/
│   │   ├── repository/
│   │   └── service/
│   ├── src/main/resources/
│   │   ├── db/migration/V1__create_livros.sql
│   │   └── application.properties
│   ├── Dockerfile
│   ├── docker-compose.yml
│   └── pom.xml
├── frontend/
│   ├── src/app/features/livros/
│   ├── src/app/...
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── proxy.conf.js
│   └── package.json
├── .env.example
└── .gitignore
```

## Pré-requisitos

- JDK 21
- Node.js 22 ou 24 + npm; `packageManager` pede npm 12.2.0
- MySQL 8.4 ou compatível
- Maven wrapper incluído (`mvnw` / `mvnw.cmd`); Maven global não é obrigatório
- Docker + Docker Compose **somente** para rota conteinerizada

## Configuração

```powershell
Copy-Item .env.example .env
```

Preencha `.env` localmente. **Não versione `.env`.** Substitua senhas de exemplo. Se qualquer senha real já foi commitada ou publicada, remova-a do histórico **e rotacione** a credencial.

Variáveis usadas:

| Variável | Finalidade | Exemplo local |
|---|---|---|
| `DB_URL` | JDBC URL do Spring | `jdbc:mysql://localhost:3308/biblioteca` |
| `DB_USERNAME` | usuário MySQL | `root` (dev; prefira usuário restrito) |
| `DB_PASSWORD` | senha MySQL / root no Compose atual | valor local forte |
| `SERVER_PORT` | porta backend | `8083` |
| `BACKEND_PORT` | porta publicada no Compose + proxy local | `8083`; use `8084` se `8083` estiver ocupada |
| `CORS_ALLOWED_ORIGINS` | origens permitidas | `http://localhost:4200` |

No Compose atual, `MYSQL_ROOT_PASSWORD` no `.env.example` é **documentação de migração, não uma variável lida**; a senha root efetiva vem de `DB_PASSWORD`. Evolua para usuário da aplicação + `MYSQL_USER`/`MYSQL_PASSWORD` + `MYSQL_ROOT_PASSWORD` separados.

No Docker, `DB_URL` interno deve apontar para `jdbc:mysql://mysql:3306/biblioteca`, não `localhost`. O Compose já define isso. Banco MySQL local exposto em `localhost:3308`; backend em `localhost:8083`; frontend em `localhost:4200`.

## Execução com Docker Compose

```powershell
cd backend
docker compose --env-file ../.env up -d --build
```

- Banco: `mysql:3306` dentro da rede; `localhost:3308` no host.
- Backend: `http://localhost:8083`.
- Frontend: `http://localhost:4200`.
- Flyway aplica `V1__create_livros.sql` em banco novo; banco já criado com `ddl-auto=update` precisa ter schema reconciliado antes de `validate`.
- Healthcheck MySQL + `depends_on` espera disponibilidade.
- Logs: `docker compose logs -f backend mysql`.
- Parar sem apagar dados: `docker compose down`. **Não use `down -v`** sem backup/confirmação, pois apaga volume e dados.

## Execução manual

### Backend

MySQL com banco `biblioteca`; `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SERVER_PORT` carregados no ambiente ou por `.env` conforme suporte do `spring-dotenv`.

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

### Frontend

```powershell
cd frontend
npm ci
npm start
```

Abra `http://localhost:4200`. O proxy encaminha `/api` a `http://localhost:8083`. `npm start` executa `ng serve --proxy-config proxy.conf.js`.

## API

```http
GET    /api/biblioteca?page=0&size=20&sort=titulo,asc&q=...&categoria=...
GET    /api/biblioteca/{id}
POST   /api/biblioteca
PUT    /api/biblioteca/{id}
DELETE /api/biblioteca/{id}
```

Corpo (`POST`; `PUT` usa o mesmo contrato e substitui metadados + `quantidadeTotal`):

```json
{
  "titulo": "Clean Code",
  "autor": "Robert C. Martin",
  "isbn": "9780132350884",
  "editora": "Prentice Hall",
  "anoPublicacao": 2008,
  "categoria": "Tecnologia",
  "quantidadeTotal": 3
}
```

Resposta inclui `id`, campos acima, `quantidadeDisponivel`, `criadoEm`, `atualizadoEm`, `versao`.

- `POST`: `201`, `400`, `409`; `Location`.
- `GET`: `200`, `404`; lista `Page`.
- `PUT`: `200`, `400`, `404`, `409`.
- `DELETE`: `204`, `404`, `409` quando houver restrições.
- `size` máximo `100`; `sort` só propriedades whitelisted no service.
- `quantidadeDisponivel` é controlada pela aplicação, não recebida livremente no request.
- Neste MVP `DELETE` ainda pode falhar `409` por FK em extensões; hoje `livros` isolado usa `204`.

## Verificação

```powershell
cd backend
.\mvnw.cmd clean test                 # testes unitários; integração MySQL separada
.\mvnw.cmd -DskipTests compile
```

```powershell
cd frontend
npm ci
npm test -- --watch=false
npm run build
```

Checks feitos no scaffold/MVP: backend `BibliotecaServiceTest`; backend compile; frontend testes; frontend production build. **Testcontainers + integração MySQL, testes de API, e2e e verificação Docker não foram executados porque Docker daemon/MySQL não estão disponíveis.** Não remova `BlumenauApplicationTests` sem substituir; `contextLoads` exige banco em `mvn test`, ou deve rodar em perfil test isolado.

## Segurança e produção

Antes de produção:
- rotacionar segredos; nunca logar `.env`, senhas, tokens ou dados pessoais; usar secrets do ambiente;
- usuário MySQL com permissões mínimas; não root; TLS; backups + teste de restore;
- `spring.jpa.hibernate.ddl-auto=validate`; Flyway revisado; `show-sql=false`;
- Spring Security, autenticação, roles `MEMBER/LIBRARIAN/ADMIN`, autorização por endpoint/objeto; CSRF conforme estratégia;
- CORS allowlist; rate limiting; headers/CSP; CSRF/XSS; LGPD/dados pessoais; retenção;
- `Actuator`, métricas, logs JSON, correlation id, healthchecks, monitoring, backups;
- imagem Docker non-root; versões fixadas; scan de vulnerabilidades; CI `clean verify`, frontend lint/test/build, secret scan.

## Próximos aprimoramentos da biblioteca

1. **Obra vs exemplar**: `obras`, `exemplares`, barcode/QR, localização, condição; autores, editoras, categorias, tags, capas; validação ISBN.
2. **Leitores**: cadastro, tipos, status, contato, limite, suspensão, LGPD; roles e autenticação.
3. **Circulação**: empréstimo, devolução, prazo, renovação, atraso, multa, perda/dano; regras por leitor; concorrência `FOR UPDATE`; histórico.
4. **Reservas**: fila, prioridade, prazo de retirada, expiração, notificações; renovação condicional; notificações e-mail/SMS.
5. **Operação**: inventário, entrada/baixa, relatórios, dashboard, auditoria, exportação; scheduled jobs; multi-filial; e-books; recomendações.
