# Etapa 1: compilar o Angular
FROM node:22-alpine AS build

WORKDIR /app

COPY package*.json ./

# package-lock.json foi gerado com npm 12; Node 22 traz npm 10 por padrão.
RUN npm install -g npm@12.2.0
RUN npm ci

COPY . .
RUN npm run build

# Etapa 2: servir os arquivos pelo Nginx
FROM nginx:alpine

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist/biblioteca/browser/ /usr/share/nginx/html/

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
