# Biblioteca — Frontend Angular

App ativo: `frontend/`. Consulte o [README principal](../README.md).

```powershell
npm ci
npm start                         # http://localhost:4200; proxy lê BACKEND_PORT do ../.env
npm test -- --watch=false
npm run build
```

O proxy (`proxy.conf.js`) lê o `.env` da raiz e encaminha `/api` para `http://localhost:${BACKEND_PORT}` (padrão `8083`). Defina `BACKEND_PORT` no `.env` se o backend estiver em Docker em outra porta, como `8084`. Output: `dist/biblioteca/browser`.

## Telas

- `/livros`, `/livros/novo`, `/livros/editar/:id` — acervo.
- `/leitores`, `/leitores/novo`, `/leitores/editar/:id` — cadastro de leitores e situação.
- `/emprestimos`, `/emprestimos/novo` — circulação; a devolução é registrada na própria lista.

Docker + Nginx: `docker build -t biblioteca-frontend .`.
