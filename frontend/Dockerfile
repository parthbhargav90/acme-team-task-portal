# Stage 1: Build React frontend
FROM node:24-alpine3.24 AS build

WORKDIR /app

COPY package*.json ./
RUN npm install

COPY . .
RUN npm run build

# Stage 2: Serve frontend using Nginx
FROM nginx:stable-alpine3.24

# Upgrade Alpine OS packages to patched versions
RUN apk update && apk upgrade --no-cache

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80