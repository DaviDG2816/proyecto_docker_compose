# ============================================================
# Frontend estático servido por Nginx
# ============================================================
FROM nginx:latest

# Configuración del sitio + proxy al backend
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Archivo estático
COPY index.html /usr/share/nginx/html/index.html

EXPOSE 80
