# 📚 Sistema de Gerenciamento de Biblioteca

Aplicação full-stack para gerenciamento de acervo, com **Spring Boot + Java + MySQL** no backend e **Angular** no frontend.

O escopo atual é um **MVP de CRUD de livros**. Empréstimos, reservas, multas, autenticação e relatórios ainda são próximos passos.

---

## Sumário

- [O que está implementado](#o-que-está-implementado)
- [Tecnologias](#tecnologias)
- [Estrutura](#estrutura)
- [Pré-requisitos](#pré-requisitos)
- [Configuração do `.env`](#configuração-do-env)
- [Execução com Docker](#execução-com-docker)
- [Execução manual](#execução-manual)
- [Banco de dados e Flyway](#banco-de-dados-e-flyway)
- [API](#api)
- [Testes e verificação](#testes-e-verificação)
- [Solução de problemas](#solução-de-problemas)
- [Segurança](#segurança)
- [Próximos passos](#próximos-passos)

---

## O que está implementado

### Backend

- API REST em `/api/biblioteca`.
- CRUD de livros: criar, listar, buscar, atualizar e remover.
- Paginação, ordenação, busca por título/autor/ISBN/editora/categoria e filtro por categoria.
- Validação de entrada com Jakarta Validation.
- DTOs separados da entidade, mapper, service transacional e repository JPA.
- Erros padronizados com `ProblemDetail`: `400`, `404`, `409` e `500`.
- Regras de quantidade:
  - exemplares disponíveis não ficam negativos;
  - redução do total preserva exemplares já emprestados;
  - disponibilidade não pode exceder o total;
  - ISBN normalizado e único quando informado.
- Controle de concorrência com `@Version` e `open-in-view=false`.
- Migration **Flyway** `V1__create_livros.sql`.
- CORS configurável por `CORS_ALLOWED_ORIGINS`.
- Usuário MySQL da aplicação separado do `root` no Docker Compose.

### Frontend

- Angular standalone com lazy loading, reactive forms e signals.
- Lista responsiva com busca, filtro por categoria, paginação, editar e remover com confirmação.
- Formulário de criação/edição com validação e mensagens de erro do backend.
- Estados de loading, vazio e erro, com opção de tentar novamente.
- Proxy local `/api` configurável por `BACKEND_PORT`.
- Docker multi-stage + Nginx, com fallback de SPA e proxy `/api/` para o backend.
- App shell, navegação, tema claro/escuro e interface em `pt-BR`.

---

## Tecnologias

- **Java 21**
- **Spring Boot 4.1.1** — Spring MVC, Spring Data JPA, Validation, Flyway
- **MySQL 8.4**
- **Maven Wrapper** (`mvnw` / `mvnw.cmd`)
- **Angular 22.2**, TypeScript 6, RxJS e Vitest
- **Node.js 22/24 + npm**; a imagem Docker usa Node 22 e npm 12.2.0
- **Docker + Docker Compose** para a execução conteinerizada

> Os READMEs antigos que citam Java 17, Spring Boot 3, Angular 17 ou `frontend/biblioteca` não correspondem à configuração atual. O app ativo é `frontend/`; `frontend/biblioteca/`, se existir, é um scaffold separado e não deve ser apagado sem confirmação.

---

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
│   ├── src/test/java/...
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
├── .gitignore
└── README.md
```

---

## Pré-requisitos

- JDK 21
- Node.js 22 ou 24 + npm
- MySQL 8.4 (ou compatível) **ou** Docker
- Maven Wrapper incluído; Maven global não é obrigatório
- Docker + Docker Compose apenas para a rota conteinerizada

---

## Configuração do `.env`

O `.env` fica na **raiz do projeto** e não deve ser versionado.

```powershell
Copy-Item .env.example .env    # se .env.example existir no seu checkout
notepad .env
```

> Neste repositório o `.env.example` está atualmente listado no `.gitignore`. Se ele não estiver disponível em um clone novo, crie o `.env` manualmente com o modelo abaixo.

```dotenv
# Spring Boot / MySQL local
DB_URL=jdbc:mysql://localhost:3308/biblioteca
DB_USERNAME=biblioteca
DB_PASSWORD=troque-me-db
SERVER_PORT=8083

# Portas publicadas pelo Docker Compose (host)
BACKEND_PORT=8083
FRONTEND_PORT=4200

# Senha do usuário root do MySQL (diferente da senha da aplicação)
MYSQL_ROOT_PASSWORD=troque-me-root

# Volume do MySQL. Troque o nome para iniciar um banco novo sem apagar o antigo.
MYSQL_VOLUME=biblioteca_mysql_data

CORS_ALLOWED_ORIGINS=http://localhost:4200,http://localhost:4201
```

### Variáveis

| Variável | Finalidade | Exemplo |
|---|---|---|
| `DB_URL` | JDBC URL usada pelo Spring | `jdbc:mysql://localhost:3308/biblioteca` |
| `DB_USERNAME` | usuário da aplicação no MySQL | `biblioteca` |
| `DB_PASSWORD` | senha do usuário da aplicação | valor local forte |
| `SERVER_PORT` | porta **interna** do backend Spring | `8083` |
| `BACKEND_PORT` | porta do backend publicada no Compose e destino do proxy local | `8083` |
| `FRONTEND_PORT` | porta do frontend publicada no Compose | `4200` |
| `MYSQL_ROOT_PASSWORD` | senha do usuário `root` do MySQL | valor local forte |
| `MYSQL_VOLUME` | nome do volume do MySQL | `biblioteca_mysql_data` |
| `CORS_ALLOWED_ORIGINS` | origens permitidas pelo CORS | `http://localhost:4200` |

O Compose cria o banco `biblioteca` e o usuário `DB_USERNAME` com acesso a ele. O backend **não conecta mais como `root`**.

Se você já possui um volume MySQL antigo com senha desconhecida, defina `MYSQL_VOLUME` com um **nome novo** para iniciar um banco limpo sem apagar o volume antigo.

---

## Execução com Docker

```powershell
cd backend
docker compose --env-file ../.env up -d --build
```

A primeira execução baixa dependências Maven/npm e pode demorar alguns minutos.

### Endereços padrão

| Serviço | Endereço |
|---|---|
| Frontend | `http://localhost:4200` |
| Backend | `http://localhost:8083` |
| MySQL (host) | `localhost:3308` |
| MySQL (rede Docker) | `mysql:3306` |

Dentro da rede Compose, o Nginx do frontend encaminha `/api/` para `http://backend:8083`. O navegador acessa apenas o frontend.

### Se as portas estiverem ocupadas

Basta alterar o `.env`, sem mexer no código:

```dotenv
BACKEND_PORT=8084
FRONTEND_PORT=4201
```

```powershell
cd backend
docker compose --env-file ../.env up -d --build
```

Resultado:

- Frontend: `http://localhost:4201`
- Backend: `http://localhost:8084`

> O `SERVER_PORT` interno pode continuar `8083`. Dentro do contêiner, o backend escuta em `8083`; o Compose apenas publica essa porta no host como `BACKEND_PORT`.

### Comandos úteis

```powershell
# status
docker compose --env-file ../.env ps

# logs
docker compose --env-file ../.env logs -f backend mysql frontend

# parar sem apagar dados
docker compose --env-file ../.env down

# reconstruir apenas o backend
docker compose --env-file ../.env up -d --build backend
```

> **Nunca use `down -v`** sem backup e confirmação: isso remove o volume e apaga os dados.
>
> **Não use `--remove-orphans` neste projeto sem revisar.** O nome do projeto Compose é derivado da pasta `backend` e pode coincidir com outro projeto da máquina; `--remove-orphans` poderia remover containers alheios.

---

## Execução manual

### Backend

Requer MySQL acessível e as variáveis `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`. O `SERVER_PORT` é opcional (padrão `8083`).

```powershell
cd backend

$env:DB_URL="jdbc:mysql://localhost:3308/biblioteca"
$env:DB_USERNAME="biblioteca"
$env:DB_PASSWORD="SUA_SENHA"
$env:SERVER_PORT="8084"   # use 8083 se estiver livre

.\mvnw.cmd spring-boot:run
```

Alternativamente, crie `backend/.env` com essas variáveis; o `spring-dotenv` lê o `.env` do diretório de trabalho do backend. O `.env` da raiz é lido pelo Compose e pelo proxy do frontend, não automaticamente pelo Spring.

Se `8083` estiver ocupada, use `SERVER_PORT=8084` e mantenha `BACKEND_PORT=8084` no `.env` para o proxy do frontend apontar para o lugar certo.

### Frontend

```powershell
cd frontend
npm ci
npm start
```

Abra `http://localhost:4200`. O comando executa:

```text
ng serve --proxy-config proxy.conf.js
```

O proxy lê `BACKEND_PORT` do `.env` da raiz e encaminha `/api` para `http://localhost:${BACKEND_PORT}`. Variáveis exportadas no terminal têm prioridade sobre o `.env`.

---

## Banco de dados e Flyway

A migration fica em:

```text
backend/src/main/resources/db/migration/V1__create_livros.sql
```

Ela cria a tabela `livros` com:

- `InnoDB`, `utf8mb4` e `utf8mb4_unicode_ci`;
- chave primária;
- `UNIQUE` em `isbn`;
- `CHECK` para quantidades, disponibilidade e ano;
- auditoria `criado_em` / `atualizado_em`;
- coluna `versao` para optimistic locking;
- índices para título, autor, categoria, editora, disponibilidade e ISBN.

Configuração relevante:

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.open-in-view=false
spring.flyway.enabled=true
```

> **Spring Boot 4:** a auto-configuração do Flyway não vem apenas com `flyway-core`. O `pom.xml` inclui `spring-boot-starter-flyway` e `flyway-mysql`. Sem o starter, o Flyway não roda e o Hibernate falha com `Schema validation: missing table [livros]`.

Em um banco novo, o Flyway aplica a `V1` automaticamente na primeira inicialização. Em um banco já existente, reconcilie o schema antes de usar `validate`; não apague volumes sem backup.

---

## API

Base: `/api/biblioteca`

```http
GET    /api/biblioteca?page=0&size=20&sort=titulo,asc&q=...&categoria=...
GET    /api/biblioteca/{id}
POST   /api/biblioteca
PUT    /api/biblioteca/{id}
DELETE /api/biblioteca/{id}
```

### Corpo de criação/atualização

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

A resposta inclui `id`, os campos acima, `quantidadeDisponivel`, `criadoEm`, `atualizadoEm` e `versao`.

### Parâmetros da listagem

| Parâmetro | Descrição |
|---|---|
| `page` | página, começando em `0` |
| `size` | tamanho da página; máximo `100` |
| `sort` | propriedade e direção, ex.: `titulo,asc` |
| `q` | busca em título, autor, ISBN, editora e categoria |
| `categoria` | filtro exato por categoria |

A ordenação usa uma whitelist no service. `quantidadeDisponivel` é controlada pela aplicação e não é recebida livremente no request.

### Códigos de resposta

| Operação | Sucesso | Erros possíveis |
|---|---|---|
| `POST` | `201` + `Location` | `400`, `409` |
| `GET` lista | `200` | `400` |
| `GET` por id | `200` | `404` |
| `PUT` | `200` | `400`, `404`, `409` |
| `DELETE` | `204` | `404`, `409` |

Erros usam `ProblemDetail`; erros de validação incluem `fieldErrors`.

---

## Testes e verificação

### Backend

```powershell
cd backend
.\mvnw.cmd -Dtest=BibliotecaServiceTest test
.\mvnw.cmd -DskipTests compile
```

Resultado atual: **4 testes, 0 falhas** (`BibliotecaServiceTest`).

O `.\mvnw.cmd test` completo inclui `BlumenauApplicationTests.contextLoads`, que exige MySQL disponível. Rode-o com o banco ativo ou em um perfil de teste isolado.

### Frontend

```powershell
cd frontend
npm ci
npm test -- --watch=false
npm run build
```

Resultado atual: **2 testes, 0 falhas**; build de produção em `dist/biblioteca/browser`.

### Docker

Verificado nesta configuração:

- MySQL 8.4 saudável;
- Flyway aplicando `V1__create_livros.sql`;
- backend iniciando com `ddl-auto=validate`;
- Nginx servindo o Angular e encaminhando `/api/`;
- `POST`, `GET`, `PUT` e `DELETE` reais contra o banco;
- proxy do frontend retornando `200`.

Testcontainers, testes automatizados de integração da API e e2e ainda não estão implementados.

---

## Solução de problemas

### `403 Forbidden` em `/api/...`

Provavelmente outro serviço está ocupando a porta para a qual o proxy aponta. Verifique:

```powershell
Get-NetTCPConnection -LocalPort 8083 -State Listen
```

Se a porta pertencer a outro projeto, altere no `.env`:

```dotenv
BACKEND_PORT=8084
```

Reinicie o backend/Docker e o `npm start`. O proxy lê o novo valor do `.env`.

### `502 Bad Gateway` no frontend

O proxy não conseguiu falar com o backend. Confira:

```powershell
docker compose --env-file ../.env ps
docker compose --env-file ../.env logs backend
```

O backend precisa estar pronto antes da requisição. Se estiver rodando localmente, confirme `SERVER_PORT` e `BACKEND_PORT`.

### `The "DB_PASSWORD" variable is not set`

O Compose foi executado sem o `.env` correto. Rode a partir de `backend`:

```powershell
docker compose --env-file ../.env up -d --build
```

### `Schema validation: missing table [livros]`

O Flyway não executou. Verifique:

1. `spring-boot-starter-flyway` e `flyway-mysql` no `pom.xml`;
2. logs do backend procurando por `Flyway` / `Migrating schema`;
3. se o banco/volume é o esperado (`MYSQL_VOLUME`).

### `Access denied for user` no MySQL

As credenciais não correspondem ao volume existente. O volume guarda a senha criada na primeira inicialização. Para um banco novo, altere `MYSQL_VOLUME` no `.env` e suba novamente; o volume antigo permanece intacto.

### `npm ci` falha no Docker por causa do lockfile

O `package-lock.json` é gerado com npm 12. O `frontend/Dockerfile` instala `npm@12.2.0` antes do `npm ci` justamente para manter compatibilidade com o Node 22.

### Porta `4200` já em uso

O `ng serve` ou outro frontend pode estar rodando. Pare o processo ou use `FRONTEND_PORT` diferente no Docker. Para o `ng serve`, encerre o terminal anterior e rode `npm start` de novo.

---

## Segurança

- `.env` é ignorado pelo Git. **Não versione segredos.**
- Use senhas fortes e diferentes para aplicação e `root`.
- Se alguma credencial real já foi commitada ou publicada, **rotacione a senha** e remova do histórico; apagar o arquivo não revoga a exposição.
- O Compose já usa um usuário de aplicação em vez de `root`.
- Antes de produção:
  - TLS, backups e teste de restore;
  - usuário MySQL com permissões mínimas;
  - Spring Security, autenticação, autorização e roles;
  - CORS allowlist, rate limiting, headers/CSP e proteção CSRF/XSS;
  - LGPD, retenção e tratamento de dados pessoais;
  - Actuator, métricas, logs estruturados, healthchecks e monitoramento;
  - imagem Docker non-root, versões fixadas e scan de vulnerabilidades;
  - CI com `clean verify`, testes/build do frontend e secret scan.

> Recomendação: mantenha um `.env.example` versionado **sem valores reais** para facilitar o setup. Neste repositório ele está atualmente no `.gitignore`; se essa não for a intenção, remova essa linha e versione o exemplo.

---

## Próximos passos

1. **Obra vs exemplar**: tabelas `obras` e `exemplares`, código de barras/QR, localização, condição, autores, editoras, categorias e capas.
2. **Leitores**: cadastro, tipos, status, contato, limites, suspensão e LGPD.
3. **Circulação**: empréstimo, devolução, prazo, renovação, atraso, multa, perda/dano e histórico.
4. **Reservas**: fila, prioridade, prazo de retirada, expiração e notificações.
5. **Operação**: inventário, entrada/baixa, relatórios, dashboard, auditoria e exportação.
6. **Segurança**: autenticação, roles `MEMBER/LIBRARIAN/ADMIN`, autorização por endpoint/objeto e auditoria.
7. **Qualidade**: Testcontainers, testes de integração da API, e2e e pipeline CI.
