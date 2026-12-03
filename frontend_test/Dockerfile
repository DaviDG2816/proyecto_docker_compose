# ============================================================
# Frontend estático servido por Nginx
# ============================================================
FROM nginx:latest

# Configuración del sitio + proxy a /lista
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Archivos estáticos
COPY index.html /usr/share/nginx/html/index.html
COPY app.js /usr/share/nginx/html/app.js

EXPOSE 80
