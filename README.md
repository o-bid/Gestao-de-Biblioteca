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
- Service HTTP `/api/biblioteca`; proxy local lê `BACKEND_PORT` do `.env` (padrão `8083`).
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
| `DB_USERNAME` | usuário da aplicação no MySQL | `biblioteca` |
| `DB_PASSWORD` | senha do usuário da aplicação | valor local forte |
| `SERVER_PORT` | porta interna do backend Spring | `8083` |
| `BACKEND_PORT` | porta do backend publicada no Compose + destino do proxy local | `8083`; use outra se estiver ocupada |
| `FRONTEND_PORT` | porta do frontend publicado no Compose | `4200` |
| `MYSQL_ROOT_PASSWORD` | senha root do MySQL (usuário separado da aplicação) | valor local forte |
| `MYSQL_VOLUME` | nome do volume do MySQL | `biblioteca_mysql_data` |
| `CORS_ALLOWED_ORIGINS` | origens permitidas | `http://localhost:4200,http://localhost:4201` |

O Compose cria o usuário da aplicação (`DB_USERNAME`) com acesso ao banco `biblioteca`; o backend não conecta mais como `root`. Se você já tem um volume MySQL antigo com outra senha, defina `MYSQL_VOLUME` com um nome novo para iniciar um banco limpo **sem apagar o volume antigo**.

No Docker, `DB_URL` interno deve apontar para `jdbc:mysql://mysql:3306/biblioteca`, não `localhost`. O Compose já define isso. Banco MySQL exposto em `localhost:3308`; backend em `localhost:${BACKEND_PORT}`; frontend em `localhost:${FRONTEND_PORT}`.

> O nome do projeto Compose é derivado da pasta `backend`. Se outro projeto na máquina também usa uma pasta `backend`, o `docker compose` pode listar containers alheios como *orphans*. **Nunca use `--remove-orphans` aqui**, pois isso pode remover containers de outro projeto.

## Execução com Docker Compose

```powershell
Copy-Item .env.example .env    # se ainda não existir
# edite o .env: DB_PASSWORD, MYSQL_ROOT_PASSWORD, BACKEND_PORT, FRONTEND_PORT

cd backend
docker compose --env-file ../.env up -d --build
```

Com `.env` de exemplo, o frontend fica em `http://localhost:4200`. Se a `4200` ou a `8083` já estiverem ocupadas por outro projeto, troque `FRONTEND_PORT` e `BACKEND_PORT` no `.env`. Exemplo já testado nesta máquina:

```dotenv
BACKEND_PORT=8084
FRONTEND_PORT=4201
```

- Banco: `mysql:3306` dentro da rede; `localhost:3308` no host.
- Backend: `http://localhost:${BACKEND_PORT}`.
- Frontend: `http://localhost:${FRONTEND_PORT}` (Nginx encaminha `/api` para `backend:8083` dentro da rede).
- Flyway aplica `V1__create_livros.sql` em banco novo; banco já criado com `ddl-auto=update` precisa ter schema reconciliado antes de `validate`.
- Healthcheck MySQL + `depends_on` espera disponibilidade.
- Logs: `docker compose logs -f backend mysql`.
- Parar sem apagar dados: `docker compose down`. **Não use `down -v`** sem backup/confirmação, pois apaga o volume e os dados.
- Para recriar o banco do zero, prefira mudar `MYSQL_VOLUME` no `.env`; o volume antigo permanece intacto.

## Execução manual

### Backend

MySQL com banco `biblioteca`; `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SERVER_PORT` carregados no ambiente ou por `.env` conforme suporte do `spring-dotenv`.

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Se `8083` estiver ocupada, defina `$env:SERVER_PORT="8084"` e mantenha `BACKEND_PORT=8084` no `.env` para o proxy do frontend. O `.env` da raiz é lido pelo Compose e pelo proxy; para o backend local, exporte as variáveis no terminal ou crie `backend/.env`.

### Frontend

```powershell
cd frontend
npm ci
npm start
```

Abra `http://localhost:4200`. O proxy encaminha `/api` para `http://localhost:${BACKEND_PORT}`, lendo o `.env` da raiz. `npm start` executa `ng serve --proxy-config proxy.conf.js`.

Se o frontend estiver em Docker (`FRONTEND_PORT`) e você também quiser usar o `ng serve`, use portas diferentes para não conflitar. O `ng serve` continua apontando para o backend publicado (`BACKEND_PORT`).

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

Checks feitos: backend `BibliotecaServiceTest`; backend compile; frontend testes; frontend production build; **Docker Compose com MySQL 8.4 + Flyway + backend + Nginx**, incluindo `POST/GET/PUT/DELETE` reais e proxy do frontend. Testcontainers e e2e automatizados continuam pendentes. Não remova `BlumenauApplicationTests` sem substituir; `contextLoads` exige banco em `mvn test`, ou deve rodar em perfil test isolado.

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
