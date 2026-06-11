# ── Stage 1: Build ─────────────────────────────────────
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci --quiet
COPY . .
RUN npm run build -- --configuration production

# ── Stage 2: Serve ─────────────────────────────────────
FROM nginx:1.27-alpine
COPY --from=build /app/dist/tournament-ui/browser /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
