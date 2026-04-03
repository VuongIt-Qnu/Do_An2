# Stage 1: Build React app
FROM node:20-alpine AS builder
WORKDIR /app

# Copy package files trước để cache
COPY package.json ./

# Cài dependencies (dùng npm install thay vì npm ci vì chưa có package-lock.json)
RUN npm install

# Copy source code
COPY . .

# Build production (output ra thư mục dist)
RUN npm run build

# Stage 2: Serve bằng Nginx (rất nhẹ và nhanh)
FROM nginx:stable-alpine

# Copy build output từ stage 1
COPY --from=builder /app/dist /usr/share/nginx/html

# Copy cấu hình nginx (nếu cần rewrite URL cho React Router)
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]