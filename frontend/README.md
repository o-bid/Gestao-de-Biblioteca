# Biblioteca — Frontend Angular

App ativo: `frontend/`. Consulte o [README principal](../README.md).

```powershell
npm ci
npm start                         # http://localhost:4200, proxy /api → localhost:8083
npm test -- --watch=false
npm run build
```

Output: `dist/biblioteca/browser`. Rotas: `/livros`, `/livros/novo`, `/livros/editar/:id`. Docker + Nginx: `docker build -t biblioteca-frontend .`.
