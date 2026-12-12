# 📚 Sistema de Gerenciamento de Biblioteca

Aplicação full-stack para gerenciamento de biblioteca, com **Spring Boot + Java + MySQL** no backend e **Angular** no frontend.

O escopo atual cobre o **acervo de livros**, o **cadastro de leitores** e a **circulação básica** (empréstimo e devolução). Reservas, multas, renovação, autenticação e relatórios ainda são próximos passos.

---

## Sumário

- [O que está implementado](#o-que-está-implementado)
- [Tecnologias](#tecnologias)
- [Estrutura](#estrutura)
- [Pré-requisitos](#pré-requisitos)
- [Configuração do ambiente](#configuração-do-ambiente)
- [Execução com Docker](#execução-com-docker)
- [Execução manual](#execução-manual)
- [Banco de dados e Flyway](#banco-de-dados-e-flyway)
- [API](#api)
- [Testes e verificação](#testes-e-verificação)
- [Solução de problemas](#solução-de-problemas)
- [Versionamento e branches](#versionamento-e-branches)
- [Segurança](#segurança)
- [Próximos passos](#próximos-passos)

---

## O que está implementado

### Backend

- API REST em `/api/auth`, `/api/biblioteca`, `/api/leitores`, `/api/emprestimos`, `/api/multas`, `/api/usuarios` e `/api/dashboard`.
- Autenticação stateless com JWT (HS256), senhas com BCrypt, perfis `ADMIN` e `BIBLIOTECARIO` e rotas protegidas por perfil.
- CRUD de livros: criar, listar, buscar, atualizar e remover.
- CRUD de leitores com nome, e-mail, telefone, documento e situação (ativo/inativo); e-mail e documento únicos.
- CRUD de usuários do sistema (somente `ADMIN`), com proteção contra remover/desativar o último administrador ativo.
- Cadastro público de novos bibliotecários em `/api/auth/cadastro`, criado como inativo até a aprovação de um administrador (`PATCH /api/usuarios/{id}/ativo`).
- Painel agregado em `/api/dashboard` com indicadores do acervo, circulação, leitores, multas e últimos movimentos.
- Carga opcional de dados de demonstração no start (`SEED_FAKE_DATA=true`), idempotente, com livros, leitores, empréstimos e multas.
- Circulação: registro de empréstimo, consulta e devolução, com status `ATIVO`/`DEVOLVIDO`.
- Multas geradas automaticamente na devolução com atraso, com valor diário configurável e ação de pagamento.
- Paginação, ordenação, busca textual e filtros por categoria, situação do leitor e status do empréstimo.
- Validação de entrada com Jakarta Validation.
- DTOs separados da entidade, mapper, service transacional e repository JPA.
- Erros padronizados com `ProblemDetail`: `400`, `404`, `409` e `500`.
- Regras de quantidade:
    - exemplares disponíveis não ficam negativos;
    - redução do total preserva exemplares já emprestados;
    - disponibilidade não pode exceder o total;
    - ISBN normalizado e único quando informado.
- Regras de circulação:
    - apenas leitor ativo e livro com exemplar disponível podem receber empréstimo;
    - o mesmo leitor não pode ter dois empréstimos ativos do mesmo livro;
    - leitor com multa pendente não pode realizar novo empréstimo;
    - o empréstimo baixa `quantidadeDisponivel` e a devolução restaura;
    - a data do empréstimo não pode ser futura e a devolução prevista não pode ser anterior;
    - atraso e dias de atraso são calculados na resposta;
    - livro ou leitor com histórico de empréstimo não pode ser excluído (preserva o histórico).
- Multas:
    - criadas na devolução quando há atraso, com `valor = diasAtraso × MULTA_VALOR_DIARIA`;
    - uma multa por empréstimo, com status `PENDENTE`/`PAGA`;
    - pagamento registra a data e não pode ser repetido.
- Controle de concorrência com `@Version` e `open-in-view=false`.
- Migrations **Flyway** `V1__create_livros.sql`, `V2__create_leitores_e_emprestimos.sql` e `V3__create_usuarios_e_multas.sql`.
- CORS configurável por `CORS_ALLOWED_ORIGINS`.
- Usuário MySQL da aplicação separado do `root` no Docker Compose.

### Frontend

- Angular standalone com lazy loading, reactive forms e signals.
- Login com JWT, guarda de rotas, interceptor que adiciona o token e trata `401`.
- Tela pública de cadastro em `/cadastro`, com confirmação de senha e aviso de aprovação pendente.
- Painel inicial em `/painel` com cartões de indicadores, últimos empréstimos e últimas multas.
- Navegação condicionada ao perfil: a aba **Usuários** aparece apenas para administradores.
- Acervo: lista responsiva com busca, filtro por categoria, paginação, editar e remover com confirmação.
- Leitores: lista com busca e filtro por situação; formulário de criação/edição com validação, contato e documento.
- Empréstimos: lista com busca e filtro por status, indicação de atraso e ação de devolução; formulário com seleção de livro disponível e leitor ativo.
- Multas: lista com busca e filtro por situação, valor em BRL e ação de registrar pagamento.
- Usuários: lista e formulário de criação/edição, com perfil, situação e troca de senha; aprovação/desativação direto na lista.
- Formulários com validação e mensagens de erro do backend.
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
│   │   ├── db/migration/
│   │   │   ├── V1__create_livros.sql
│   │   │   └── V2__create_leitores_e_emprestimos.sql
│   │   └── application.properties
│   ├── src/test/java/...
│   ├── Dockerfile
│   ├── docker-compose.yml
│   └── pom.xml
├── frontend/
│   ├── src/app/features/livros/
│   ├── src/app/features/leitores/
│   ├── src/app/features/emprestimos/
│   ├── src/app/shared/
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

## Configuração do ambiente

O projeto usa um arquivo `.env` na **raiz**, não versionado, para configurações e credenciais locais. Nenhuma chave, senha ou credencial real deve ser colocada neste README nem no repositório.

```powershell
Copy-Item .env.example .env    # se .env.example existir no seu checkout
notepad .env
```

> Se o `.env.example` não estiver disponível, crie o `.env` manualmente usando apenas os nomes de variáveis da tabela abaixo. Os valores são definidos por você e permanecem somente no seu ambiente.

### Variáveis

| Variável | Finalidade |
|---|---|
| `DB_URL` | endereço JDBC do MySQL |
| `DB_USERNAME` | usuário da aplicação no MySQL |
| `DB_PASSWORD` | senha do usuário da aplicação |
| `SERVER_PORT` | porta **interna** do backend Spring (padrão `8083`) |
| `BACKEND_PORT` | porta do backend publicada no Compose e destino do proxy local |
| `FRONTEND_PORT` | porta do frontend publicada no Compose |
| `MYSQL_ROOT_PASSWORD` | senha do usuário `root` do MySQL, separada da aplicação |
| `MYSQL_VOLUME` | nome do volume do MySQL |
| `CORS_ALLOWED_ORIGINS` | origens permitidas pelo CORS |
| `JWT_SECRET` | segredo HS256 com no mínimo 32 caracteres; obrigatório |
| `JWT_EXPIRATION_MINUTES` | validade do token em minutos (padrão `120`) |
| `ADMIN_EMAIL` | e-mail do administrador inicial |
| `ADMIN_PASSWORD` | senha do administrador inicial |
| `MULTA_VALOR_DIARIA` | valor cobrado por dia de atraso (padrão `2.00`) |
| `SEED_FAKE_DATA` | `true` cria dados de demonstração no primeiro start (padrão `false`) |

Preencha `DB_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `JWT_SECRET` e `ADMIN_PASSWORD` no `.env` com valores fortes e diferentes entre si. Gere o segredo JWT com `openssl rand -base64 48` (ou outro gerador seguro).

O Compose cria o banco `biblioteca` e o usuário definido em `DB_USERNAME` com acesso a ele. O backend não conecta como `root`.

Se você já possui um volume MySQL antigo com senha desconhecida, defina `MYSQL_VOLUME` com um **nome novo** para iniciar um banco limpo sem apagar o volume antigo.

### Dados de demonstração

Com `SEED_FAKE_DATA=true`, o backend cria no primeiro start uma carga de exemplo: 10 livros, 6 leitores, 10 empréstimos (incluindo atrasados) e 3 multas. A carga é idempotente e usa um leitor marcador, portanto não duplica dados a cada reinício. Use apenas em desenvolvimento/testes e volte para `false` em produção.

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

Requer MySQL acessível e as variáveis `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` definidas no ambiente ou em `backend/.env`. O `SERVER_PORT` é opcional.

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Os valores de conexão e senha não são documentados aqui. Configure-os no seu ambiente local ou em `backend/.env`; o `spring-dotenv` lê o `.env` do diretório de trabalho do backend. O `.env` da raiz é lido pelo Compose e pelo proxy do frontend, não automaticamente pelo Spring.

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

As migrations ficam em:

```text
backend/src/main/resources/db/migration/
├── V1__create_livros.sql
└── V2__create_leitores_e_emprestimos.sql
```

`V1__create_livros.sql` cria a tabela `livros` com:

- `InnoDB`, `utf8mb4` e `utf8mb4_unicode_ci`;
- chave primária;
- `UNIQUE` em `isbn`;
- `CHECK` para quantidades, disponibilidade e ano;
- auditoria `criado_em` / `atualizado_em`;
- coluna `versao` para optimistic locking;
- índices para título, autor, categoria, editora, disponibilidade e ISBN.

`V2__create_leitores_e_emprestimos.sql` cria:

- `leitores`, com `UNIQUE` em `email` e `documento`, situação `ativo` e índices por nome/situação;
- `emprestimos`, com FKs para `livros` e `leitores`, datas, status, `CHECK` de consistência e índices para status, livro, leitor e data;
- `ON DELETE RESTRICT`, para impedir a exclusão de livro ou leitor que possua histórico.

Configuração relevante:

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.open-in-view=false
spring.flyway.enabled=true
```

> **Spring Boot 4:** a auto-configuração do Flyway não vem apenas com `flyway-core`. O `pom.xml` inclui `spring-boot-starter-flyway` e `flyway-mysql`. Sem o starter, o Flyway não roda e o Hibernate falha com `Schema validation: missing table [livros]`.

Em um banco novo, o Flyway aplica `V1`, `V2` e `V3` automaticamente na primeira inicialização. Em um banco já existente, reconcile o schema antes de usar `validate`; não apague volumes sem backup.

---

## API

### Livros

Base: `/api/biblioteca`

```http
GET    /api/biblioteca?page=0&size=20&sort=titulo,asc&q=...&categoria=...
GET    /api/biblioteca/{id}
POST   /api/biblioteca
PUT    /api/biblioteca/{id}
DELETE /api/biblioteca/{id}
```

Corpo de criação/atualização:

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

| Parâmetro | Descrição |
|---|---|
| `page` | página, começando em `0` |
| `size` | tamanho da página; máximo `100` |
| `sort` | propriedade e direção, ex.: `titulo,asc` |
| `q` | busca em título, autor, ISBN, editora e categoria |
| `categoria` | filtro exato por categoria |

A ordenação usa uma whitelist no service. `quantidadeDisponivel` é controlada pela aplicação e não é recebida livremente no request.

### Leitores

Base: `/api/leitores`

```http
GET    /api/leitores?page=0&size=20&sort=nome,asc&q=...&ativo=true
GET    /api/leitores/{id}
POST   /api/leitores
PUT    /api/leitores/{id}
DELETE /api/leitores/{id}
```

Corpo de criação/atualização:

```json
{
  "nome": "Ana Silva",
  "email": "ana@example.com",
  "telefone": "(47) 99999-0000",
  "documento": "123.456.789-00",
  "ativo": true
}
```

- `nome` e `email` são obrigatórios; `email` é validado e normalizado para minúsculas.
- `documento` é normalizado (somente letras/números, maiúsculas) e é único quando informado.
- `ativo` é opcional no `POST` (padrão `true`); leitores inativos não podem receber empréstimos.
- `q` busca em nome, e-mail, telefone e documento; `ativo` filtra por situação.
- A exclusão é bloqueada com `409` se o leitor possuir histórico de empréstimos.

### Empréstimos

Base: `/api/emprestimos`

```http
GET  /api/emprestimos?page=0&size=20&sort=dataEmprestimo,desc&q=...&status=ATIVO
GET  /api/emprestimos/{id}
POST /api/emprestimos
POST /api/emprestimos/{id}/devolucao
```

Corpo de criação:

```json
{
  "livroId": 1,
  "leitorId": 1,
  "dataEmprestimo": "2026-12-12",
  "dataPrevistaDevolucao": "2026-12-19"
}
```

- `dataEmprestimo` é opcional (padrão: hoje) e não pode ser futura.
- `dataPrevistaDevolucao` é obrigatória e não pode ser anterior ao empréstimo.
- A criação baixa um exemplar de `quantidadeDisponivel`; a devolução restaura.
- `status` aceita `ATIVO` ou `DEVOLVIDO`; `q` busca no título/autor do livro e no nome/e-mail do leitor.
- A resposta inclui dados resumidos do livro e do leitor, datas, status, `atrasado`, `diasAtraso`, auditoria e `versao`.

### Autenticação

Base: `/api/auth`

```http
POST /api/auth/login
POST /api/auth/cadastro
GET  /api/auth/me
```

```json
{
  "email": "admin@example.com",
  "senha": "sua-senha"
}
```

A resposta do login contém `token` (JWT), `expiraEm` e os dados do `usuario`. Envie o token nas demais requisições:

```http
Authorization: Bearer <token>
```

- `POST /api/auth/login` e `POST /api/auth/cadastro` são públicos; todas as outras rotas `/api/**` exigem token válido.
- `/api/usuarios/**` exige perfil `ADMIN`.
- Token ausente, inválido ou expirado retorna `401`; perfil insuficiente retorna `403`.
- O administrador inicial é criado no primeiro start a partir de `ADMIN_EMAIL` e `ADMIN_PASSWORD`.
- `POST /api/auth/cadastro` recebe `nome`, `email` e `senha`, cria um `BIBLIOTECARIO` **inativo** e retorna `201`. O login desse usuário retorna `403` até a aprovação por um administrador.

### Painel

Base: `/api/dashboard`

```http
GET /api/dashboard
```

Retorna contadores de títulos, exemplares totais/disponíveis, empréstimos ativos/atrasados/devolvidos, leitores ativos/total, usuários pendentes, multas pendentes/pagas, valor das multas pendentes e as listas dos últimos 5 empréstimos e multas.

### Multas

Base: `/api/multas`

```http
GET  /api/multas?page=0&size=20&sort=criadoEm,desc&q=...&status=PENDENTE
GET  /api/multas/{id}
POST /api/multas/{id}/pagamento
```

- As multas são geradas automaticamente na devolução com atraso; não há `POST` manual.
- `status` aceita `PENDENTE` ou `PAGA`; `q` busca no nome/e-mail do leitor e no título do livro.
- `POST /{id}/pagamento` marca a multa como `PAGA` e grava `dataPagamento`; repetir retorna `409`.
- Leitor com multa `PENDENTE` não pode realizar novo empréstimo.

### Usuários

Base: `/api/usuarios` (somente `ADMIN`)

```http
GET    /api/usuarios?page=0&size=20&sort=nome,asc&q=...&role=ADMIN&ativo=true
GET    /api/usuarios/{id}
POST   /api/usuarios
PUT    /api/usuarios/{id}
PATCH  /api/usuarios/{id}/ativo?ativo=true
DELETE /api/usuarios/{id}
```

```json
{
  "nome": "Maria Souza",
  "email": "maria@example.com",
  "senha": "senha-com-8-ou-mais",
  "role": "BIBLIOTECARIO",
  "ativo": true
}
```

- `role` aceita `ADMIN` ou `BIBLIOTECARIO`; o padrão é `BIBLIOTECARIO`.
- `senha` é obrigatória no `POST` e opcional no `PUT` (em branco mantém a atual).
- A senha nunca é retornada; o armazenamento usa hash BCrypt.
- O último administrador ativo não pode ser removido, desativado ou rebaixado (`409`).
- `PATCH /{id}/ativo?ativo=true` aprova um cadastro pendente ou reativa um usuário; `ativo=false` desativa o acesso. A regra do último administrador também se aplica.

### Códigos de resposta

| Operação | Sucesso | Erros possíveis |
|---|---|---|
| `POST` | `201` + `Location` | `400`, `404`, `409` |
| `GET` lista | `200` | `400` |
| `GET` por id | `200` | `404` |
| `PUT` | `200` | `400`, `404`, `409` |
| `DELETE` | `204` | `404`, `409` |
| `POST /{id}/devolucao` | `200` | `404`, `409` |
| `POST /{id}/pagamento` | `200` | `404`, `409` |
| Rota protegida sem token | — | `401` |
| Rota de administrador com perfil comum | — | `403` |

Erros usam `ProblemDetail`; erros de validação incluem `fieldErrors`.

---

## Testes e verificação

### Backend

```powershell
cd backend
.\mvnw.cmd -Dtest="BibliotecaServiceTest,LeitorServiceTest,EmprestimoServiceTest,MultaServiceTest,UsuarioServiceTest,AuthServiceTest,DashboardServiceTest" test
.\mvnw.cmd -DskipTests compile
```

Resultado atual: **33 testes, 0 falhas** (`BibliotecaServiceTest`, `LeitorServiceTest`, `EmprestimoServiceTest`, `MultaServiceTest`, `UsuarioServiceTest`, `AuthServiceTest` e `DashboardServiceTest`).

O `.\mvnw.cmd test` completo inclui `BlumenauApplicationTests.contextLoads`, que exige MySQL disponível. Rode-o com o banco ativo ou em um perfil de teste isolado.

### Frontend

```powershell
cd frontend
npm ci
npm test -- --watch=false
npm run build
```

Resultado atual: **3 testes, 0 falhas**; build de produção em `dist/biblioteca/browser`.

### Docker

Verificado nesta configuração:

- MySQL 8.4 saudável;
- Flyway aplicando `V1__create_livros.sql` e `V2__create_leitores_e_emprestimos.sql`;
- backend iniciando com `ddl-auto=validate`;
- Nginx servindo o Angular e encaminhando `/api/`;
- `POST`, `GET`, `PUT` e `DELETE` reais contra o banco;
- fluxo real de leitor e empréstimo: criação de leitor, empréstimo, baixa de disponibilidade, bloqueio de duplicidade (`409`), devolução e restauração da disponibilidade;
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

## Versionamento e branches

- **`main` é o branch padrão** e deve estar sempre buildável.
- `backend` e `frontend` são branches de trabalho. Ao concluir uma mudança, faça merge em `main` por pull request.
- **Não versione artefatos gerados**: `node_modules/`, `dist/`, `.angular/`, `target/`, `.idea/` e `.agentbridge/` ficam fora do Git (veja o `.gitignore`).
- O `.env` real nunca é versionado. O `.env.example` é o único modelo versionado e contém apenas placeholders.
- A CI (`.github/workflows/ci.yml`) compila o backend, roda os testes unitários, faz build/testes do frontend e **falha se artefatos de build ou `.env` forem versionados**.

Fluxo sugerido para novas mudanças:

```powershell
git switch main
git pull
git switch -c feat/minha-melhoria

# implemente e valide localmente
git add .
git commit -m "feat: descreve a mudança"
git push -u origin feat/minha-melhoria
```

Depois abra o pull request para `main`. Antes de abrir: `git status` deve estar limpo e sem `.env`.

> Se uma credencial real já foi commitada, apagar o arquivo não revoga a exposição. Rotacione a senha e limpe o histórico com `git filter-repo` (operação destrutiva que exige `force push`).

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

> O `.env.example` é versionado apenas com placeholders. Nunca copie valores reais para ele.

---

## Próximos passos

1. **Obra vs exemplar**: tabelas `obras` e `exemplares`, código de barras/QR, localização, condição, autores, editoras, categorias e capas.
2. **Leitores avançado**: tipos, limites por tipo, suspensão, consentimento e retenção LGPD.
3. **Circulação avançada**: renovação, perda/dano, notificações por e-mail e histórico detalhado.
4. **Reservas**: fila, prioridade, prazo de retirada, expiração, disponibilidade futura e notificações.
5. **Operação**: inventário, entrada/baixa, relatórios avançados, auditoria e exportação (o painel inicial já existe).
6. **Segurança**: recuperação de senha, autorização por objeto, expiração/renovação de sessão e auditoria de acessos.
7. **Qualidade**: Testcontainers, testes de integração da API, e2e e pipeline CI.