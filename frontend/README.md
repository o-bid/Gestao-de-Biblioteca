# Biblioteca — Frontend Angular

App ativo: `frontend/`. Consulte o [README principal](../README.md).

```powershell
npm ci
npm start                         # http://localhost:4200; proxy lê BACKEND_PORT do ../.env
npm test -- --watch=false
npm run build
```

O proxy (`proxy.conf.js`) lê o `.env` da raiz e encaminha `/api` para `http://localhost:${BACKEND_PORT}` (padrão `8083`). Defina `BACKEND_PORT` no `.env` se o backend estiver em Docker em outra porta, como `8084`. Output: `dist/biblioteca/browser`. Rotas: `/livros`, `/livros/novo`, `/livros/editar/:id`. Docker + Nginx: `docker build -t biblioteca-frontend .`.
