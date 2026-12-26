# ---------- Stage 1: build the React app ----------
FROM node:20-alpine AS build
WORKDIR /app

# Install deps first (cached unless package.json changes)
COPY package.json ./
RUN npm install

# Build the static bundle into /app/dist
COPY . .
RUN npm run build

# ---------- Stage 2: serve with nginx ----------
FROM nginx:1.27-alpine

# Our config: SPA fallback + proxy /api to the api-gateway container
COPY nginx.conf /etc/nginx/conf.d/default.conf

# The compiled static files
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
