# E-Commerce API

Servicio web de E-Commerce RESTful desarrollado con **Spring Boot 4.2.0** y **Java 21** como parte de una tesis de investigación para comparar el desempeño y la superficie de ataque entre máquinas virtuales y contenedores Docker.

## 📋 Descripción General

Esta API implementa un sistema completo de comercio electrónico con las siguientes funcionalidades:

- **Gestión de identidad**: Registro y autenticación de usuarios con JWT
- **Catálogo de productos**: CRUD de productos con filtros y paginación
- **Carrito de compras**: Gestión de artículos por usuario autenticado
- **Procesamiento de pedidos**: Conversión de carrito a pedido con descuento de stock atómico

La API está diseñada siguiendo como referencia el diseño de la **API de Shopify** y cumple con los requerimientos funcionales, de rendimiento, de interfaz externa y restricciones tecnológicas definidos en la tesis.

---

## 🏗️ Arquitectura y Stack Tecnológico

| Componente | Tecnología | Versión |
|------------|------------|---------|
| **Framework** | Spring Boot | 4.2.0 |
| **Lenguaje** | Java | 21 (Eclipse Temurin LTS) |
| **Base de Datos** | PostgreSQL | 16+ (Azure Flexible Server) |
| **Migraciones** | Flyway | Integrado |
| **Seguridad** | Spring Security + OAuth2 Resource Server (JWT) | - |
| **Validación** | Bean Validation (Jakarta) | - |
| **Documentación API** | SpringDoc OpenAPI (Swagger UI) | 3.2.1 |
| **Build** | Maven | Wrapper incluido |
| **Proxy Inverso** | NGINX | 1.26+ |
| **Contenedorización** | Docker / Docker Compose | v2 |

### Perfiles de Configuración

| Perfil | Uso | Swagger UI |
|--------|-----|------------|
| `dev` | Desarrollo local con `.env` | ✅ Habilitado en `/swagger-ui.html` |
| `prod` | Producción (VM o Docker) | ❌ Deshabilitado (seguridad) |

---

## 🗄️ Modelo de Datos

### Entidades Principales

```
usuarios (1) ──────< (N) carrito_articulos >────── (N) productos
    │
    └──── (N) pedidos (1) ──────< (N) pedido_articulos >────── (N) productos
```

### Tablas

| Tabla | Descripción |
|-------|-------------|
| `usuarios` | Clientes y administradores (roles: CLIENTE, ADMIN) |
| `productos` | Catálogo con stock, precio, categoría, estado activo |
| `carrito_articulos` | Artículos del carrito por usuario (PK compuesta) |
| `pedidos` | Órdenes confirmadas con total y estado |
| `pedido_articulos` | Líneas de pedido con precio unitario histórico |

### Índices

- `idx_productos_categoria` — Filtros por categoría
- `idx_productos_precio` — Filtros por rango de precio
- `idx_pedidos_usuario` — Historial de pedidos por usuario (orden descendente)

---

## 🔌 Endpoints de la API

### Autenticación (`/api/auth`)

| Método | Endpoint | Descripción | Acceso |
|--------|----------|-------------|--------|
| `POST` | `/api/auth/registro` | Registrar nuevo cliente | Público |
| `POST` | `/api/auth/login` | Iniciar sesión, retorna JWT | Público |

### Productos (`/api/productos`)

| Método | Endpoint | Descripción | Acceso |
|--------|----------|-------------|--------|
| `GET` | `/api/productos` | Listar con filtros (nombre, categoría, precio_min, precio_max, límite, cursor) | Público |
| `GET` | `/api/productos/{id}` | Obtener producto por ID | Público |
| `POST` | `/api/productos` | Crear producto | ADMIN |
| `PUT` | `/api/productos/{id}` | Reemplazar producto | ADMIN |
| `DELETE` | `/api/productos/{id}` | Borrado lógico (marca inactivo) | ADMIN |

### Carrito (`/api/carrito`) — Requiere JWT

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/carrito` | Ver carrito completo con totales |
| `POST` | `/api/carrito/articulos` | Agregar artículo (acumula si existe) |
| `PUT` | `/api/carrito/articulos/{productoId}` | Actualizar cantidad de un artículo |
| `DELETE` | `/api/carrito/articulos/{productoId}` | Eliminar artículo específico |
| `DELETE` | `/api/carrito` | Vaciar carrito completo |

### Pedidos (`/api/pedidos`) — Requiere JWT

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `POST` | `/api/pedidos` | Crear pedido desde carrito (descuenta stock) |
| `GET` | `/api/pedidos` | Listar pedidos del usuario (paginación cursor) |
| `GET` | `/api/pedidos/{id}` | Detalle de un pedido propio |

### Health Check

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/actuator/health` | Estado de la aplicación (público) |

---

## ⚙️ Variables de Entorno Requeridas

Crea un archivo `.env` en la raíz del proyecto (para desarrollo) o configura estas variables en el entorno de despliegue:

```bash
# Base de datos PostgreSQL (Azure Flexible Server o local)
DB_URL=jdbc:postgresql://<host>:5432/ecommerce?sslmode=require
DB_USER=app_ecommerce
DB_PASSWORD=<contraseña_segura>

# JWT (obligatorio, mínimo 32 caracteres aleatorios)
JWT_SECRET=<secreto-largo-y-aleatorio>
JWT_EXPIRATION_SECONDS=3600

# Bootstrap opcional de administrador inicial
ADMIN_EMAIL=admin@example.com
ADMIN_PASSWORD=<contraseña_admin>
```

> **Nota**: En desarrollo, Spring Boot carga automáticamente `.env` gracias a `spring.config.import: optional:file:.env[.properties]` en `application-dev.yaml`.

---

## 🚀 Despliegue Local (Desarrollo)

### Prerrequisitos

- Java 21 (Eclipse Temurin recomendado)
- Maven 3.9+ (o usa `./mvnw`)
- PostgreSQL 16+ local o acceso a Azure PostgreSQL
- Docker y Docker Compose v2 (opcional, para contenedores)

### 1. Clonar y configurar

```bash
git clone <url-repositorio>
cd ecommerce-api

# Copiar y editar variables de entorno
cp .env.example .env
# Editar .env con tus credenciales
```

### 2. Ejecutar con Maven (perfil dev)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

La API estará disponible en:
- **API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Health**: http://localhost:8080/actuator/health

### 3. Ejecutar tests

```bash
./mvnw test
```

---

## 🐳 Despliegue en Contenedor Docker

### Prerrequisitos

- Docker Engine 26+
- Docker Compose v2
- Red Docker `backend_net` (se crea automáticamente)

### 1. Construir la imagen de la API

```bash
# Compilar JAR
./mvnw clean package -DskipTests

# Construir imagen Docker
docker build -t ecommerce-api:latest .
```

> **Dockerfile recomendado** (crear en la raíz del proyecto):

```dockerfile
# Dockerfile
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copiar JAR compilado
COPY target/ecommerce-api-0.0.1-SNAPSHOT.jar app.jar

# Usuario no-root para seguridad
RUN addgroup -g 1000 -S appgroup && \
    adduser -u 1000 -S appuser -G appgroup && \
    chown appuser:appgroup app.jar
USER appuser

# Puerto expuesto (interno, NGINX hará proxy)
EXPOSE 8080

# Configuración JVM optimizada para contenedores
ENV JAVA_OPTS="-Xms2g -Xmx3g -XX:MaxMetaspaceSize=512m -XX:+UseG1GC -XX:MaxGCPauseMillis=100"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### 2. Docker Compose (Producción)

Crear `docker-compose.yml` en la raíz:

```yaml
# docker-compose.yml
version: '3.8'

services:
  # API Spring Boot
  springboot:
    image: ecommerce-api:latest
    container_name: ecommerce-springboot
    environment:
      - DB_URL=${DB_URL}
      - DB_USER=${DB_USER}
      - DB_PASSWORD=${DB_PASSWORD}
      - JWT_SECRET=${JWT_SECRET}
      - JWT_EXPIRATION_SECONDS=${JWT_EXPIRATION_SECONDS:-3600}
      - ADMIN_EMAIL=${ADMIN_EMAIL:-}
      - ADMIN_PASSWORD=${ADMIN_PASSWORD:-}
      - SPRING_PROFILES_ACTIVE=prod
      - JAVA_OPTS=-Xms2g -Xmx3g -XX:MaxMetaspaceSize=512m -XX:+UseG1GC -XX:MaxGCPauseMillis=100
    networks:
      - backend_net
    restart: unless-stopped
    deploy:
      resources:
        limits:
          memory: 4G
        reservations:
          memory: 2G

  # Proxy inverso NGINX
  nginx:
    image: nginx:alpine
    container_name: ecommerce-nginx
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf:ro
      - ./certs:/etc/nginx/certs:ro  # Certificados TLS (opcional)
    depends_on:
      - springboot
    networks:
      - backend_net
    restart: unless-stopped

networks:
  backend_net:
    driver: bridge
    name: backend_net
```

### 3. Configuración NGINX (`nginx.conf`)

```nginx
# nginx.conf
events {
    worker_connections 1024;
}

http {
    include       /etc/nginx/mime.types;
    default_type  application/octet-stream;

    # Logging
    access_log /var/log/nginx/access.log;
    error_log  /var/log/nginx/error.log;

    # Upstream Spring Boot
    upstream springboot_backend {
        server springboot:8080;
        keepalive 32;
    }

    server {
        listen 80;
        server_name localhost;

        # Redirect HTTP to HTTPS (opcional, si tienes certs)
        # return 301 https://$host$request_uri;

        # Proxy a Spring Boot
        location / {
            proxy_pass http://springboot_backend;
            proxy_http_version 1.1;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
            proxy_cache_bypass $http_upgrade;
            
            # Timeouts
            proxy_connect_timeout 10s;
            proxy_send_timeout 60s;
            proxy_read_timeout 60s;
        }

        # Health check endpoint
        location /actuator/health {
            proxy_pass http://springboot_backend;
            access_log off;
        }
    }
}
```

### 4. Levantar el stack

```bash
# Cargar variables de entorno
export $(cat .env | xargs)

# Levantar servicios
docker compose up -d

# Ver logs
docker compose logs -f

# Verificar estado
docker compose ps
curl http://localhost/actuator/health
```

### 5. Detener

```bash
docker compose down
```

---

## 🖥️ Despliegue en Máquina Virtual (VM)

Basado en las especificaciones de la tesis (Sección 3.5), el entorno VM debe replicar exactamente los mismos recursos que el entorno Docker.

### Especificaciones de la VM (Idénticas a Docker)

| Recurso | Especificación |
|---------|----------------|
| **vCPU** | 4 vCPU (x86-64, virtualización anidada habilitada) |
| **RAM** | 8 GB DDR4/DDR5 (mín. 3200 MHz) |
| **Almacenamiento** | 40 GB SSD NVMe |
| **SO** | Debian 13 (Trixie) minimal, Kernel 6.x, sin GUI |
| **Java** | Eclipse Temurin 21 LTS (idéntica build) |
| **JVM** | `-Xms2g -Xmx3g -XX:MaxMetaspaceSize=512m -XX:+UseG1GC -XX:MaxGCPauseMillis=100` |
| **NGINX** | 1.26+ stable, `worker_processes auto; worker_connections 1024;` |
| **Base de Datos** | Azure Database for PostgreSQL Flexible Server (TLS 1.2+) |

### 1. Preparar la VM (Debian 13 Minimal)

```bash
# Actualizar sistema
apt update && apt upgrade -y

# Instalar dependencias base
apt install -y curl gnupg2 ca-certificates lsb-release

# Instalar Eclipse Temurin 21 JDK
apt install -y wget apt-transport-https
wget -O - https://packages.adoptium.net/artifactory/api/gpg/key/public | gpg --dearmor | tee /usr/share/keyrings/adoptium.gpg > /dev/null
echo "deb [signed-by=/usr/share/keyrings/adoptium.gpg] https://packages.adoptium.net/artifactory/deb $(lsb_release -cs) main" | tee /etc/apt/sources.list.d/adoptium.list
apt update && apt install -y temurin-21-jdk

# Verificar
java -version
# Debe mostrar: openjdk version "21.x.x" (Eclipse Temurin)

# Instalar NGINX 1.26+
apt install -y nginx

# Verificar
nginx -v
# Debe mostrar: nginx version: nginx/1.26.x
```

### 2. Configurar NGINX

```bash
# Backup config original
cp /etc/nginx/nginx.conf /etc/nginx/nginx.conf.backup

# Editar configuración
cat > /etc/nginx/nginx.conf << 'EOF'
user www-data;
worker_processes auto;
pid /run/nginx.pid;
include /etc/nginx/modules-enabled/*.conf;

events {
    worker_connections 1024;
}

http {
    sendfile on;
    tcp_nopush on;
    tcp_nodelay on;
    keepalive_timeout 65;
    types_hash_max_size 2048;
    include /etc/nginx/mime.types;
    default_type application/octet-stream;

    # Logging
    access_log /var/log/nginx/access.log;
    error_log /var/log/nginx/error.log;

    # Gzip
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_types text/plain text/css application/json application/javascript text/xml application/xml;

    upstream springboot_backend {
        server 127.0.0.1:8080;
        keepalive 32;
    }

    server {
        listen 80;
        server_name _;

        location / {
            proxy_pass http://springboot_backend;
            proxy_http_version 1.1;
            proxy_set_header Host $host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
            proxy_cache_bypass $http_upgrade;
            proxy_connect_timeout 10s;
            proxy_send_timeout 60s;
            proxy_read_timeout 60s;
        }

        location /actuator/health {
            proxy_pass http://springboot_backend;
            access_log off;
        }
    }
}
EOF

# Verificar sintaxis
nginx -t

# Reiniciar
systemctl restart nginx
systemctl enable nginx
```

### 3. Crear usuario de servicio

```bash
# Usuario dedicado para la app (sin shell, sin home)
useradd --system --no-create-home --shell /usr/sbin/nologin springboot
```

### 4. Desplegar la aplicación

```bash
# Directorio de la app
mkdir -p /opt/ecommerce-api
cd /opt/ecommerce-api

# Copiar JAR compilado (desde tu máquina de build)
# scp target/ecommerce-api-0.0.1-SNAPSHOT.jar user@vm:/opt/ecommerce-api/app.jar

# O compilar en la VM si tienes Maven
# ./mvnw clean package -DskipTests

# Ajustar permisos
chown -R springboot:springboot /opt/ecommerce-api
chmod 750 /opt/ecommerce-api
chmod 640 /opt/ecommerce-api/app.jar
```

### 5. Configurar variables de entorno (systemd)

```bash
# Crear archivo de entorno (solo root legible)
cat > /etc/ecommerce-api.env << 'EOF'
DB_URL=jdbc:postgresql://<host>.postgres.database.azure.com:5432/ecommerce?sslmode=require
DB_USER=app_ecommerce
DB_PASSWORD=<tu_contraseña>
JWT_SECRET=<secreto-largo-y-aleatorio>
JWT_EXPIRATION_SECONDS=3600
ADMIN_EMAIL=admin@example.com
ADMIN_PASSWORD=<contraseña_admin>
SPRING_PROFILES_ACTIVE=prod
JAVA_OPTS=-Xms2g -Xmx3g -XX:MaxMetaspaceSize=512m -XX:+UseG1GC -XX:MaxGCPauseMillis=100
EOF

chmod 600 /etc/ecommerce-api.env
chown root:root /etc/ecommerce-api.env
```

### 6. Servicio systemd

```bash
cat > /etc/systemd/system/springboot.service << 'EOF'
[Unit]
Description=E-Commerce API Spring Boot
After=network.target nginx.service
Wants=network.target

[Service]
Type=simple
User=springboot
Group=springboot
WorkingDirectory=/opt/ecommerce-api
EnvironmentFile=/etc/ecommerce-api.env
ExecStart=/usr/bin/java $JAVA_OPTS -jar app.jar
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal
SyslogIdentifier=ecommerce-api

# Seguridad
NoNewPrivileges=true
PrivateTmp=true
ProtectSystem=strict
ProtectHome=true
ReadWritePaths=/opt/ecommerce-api
CapabilityBoundingSet=CAP_NET_BIND_SERVICE
AmbientCapabilities=CAP_NET_BIND_SERVICE

[Install]
WantedBy=multi-user.target
EOF

# Recargar y habilitar
systemctl daemon-reload
systemctl enable springboot
systemctl start springboot

# Verificar
systemctl status springboot
journalctl -u springboot -f
```

### 7. Verificar despliegue

```bash
# Health check local
curl http://localhost:8080/actuator/health

# A través de NGINX (puerto 80)
curl http://localhost/actuator/health

# Ver logs
journalctl -u springboot -f
tail -f /var/log/nginx/access.log
```

---

## 🔐 Seguridad Perimetral (Según Tesis)

### Configuración Requerida en Ambos Entornos

| Aspecto | Configuración |
|---------|---------------|
| **TLS** | Habilitado en Azure PostgreSQL (sslmode=require) |
| **JWT** | HS256, expiración 3600s, claim `rol` para autorización |
| **BCrypt** | Cost por defecto (10) para hash de contraseñas |
| **Error Handling** | Sin stacktraces ni mensajes internos en prod (`server.error.include-message=never`) |
| **CORS** | No configurado (same-origin por defecto) |
| **Rate Limiting** | No implementado (añadir en NGINX si necesario) |

### Puertos Expuestos

| Entorno | Puerto | Servicio |
|---------|--------|----------|
| VM | 22 | SSH (gestión) |
| VM | 80/443 | NGINX (HTTP/HTTPS público) |
| VM | 8080 | Spring Boot (solo localhost, via NGINX) |
| Docker | 80/443 | NGINX container (puerto host) |
| Docker | 8080 | Spring Boot container (red interna `backend_net`) |

### Auditoría de Superficie de Ataque (OWASP/NIST)

La tesis define el uso de:
- **Nmap** — Escaneo de puertos y servicios
- **Wireshark** — Análisis de tráfico de red
- **Apache JMeter** — Pruebas de carga y estrés

```bash
# Ejemplo escaneo básico Nmap
nmap -sS -p- <IP_VM_O_DOCKER_HOST>

# Escaneo de servicios con versión
nmap -sV -p 80,443,8080,22 <IP>
```

---

## 📊 Monitoreo y Observabilidad

### Actuator Endpoints (Solo `/health` expuesto en prod)

```bash
# Health check
curl http://localhost:8080/actuator/health

# En VM vía NGINX
curl http://localhost/actuator/health
```

### Logs

| Entorno | Aplicación | NGINX |
|---------|------------|-------|
| **VM** | `journalctl -u springboot -f` | `/var/log/nginx/` |
| **Docker** | `docker compose logs -f springboot` | `docker compose logs -f nginx` |

### Métricas JVM (JMX/Prometheus opcional)

Añadir dependencia `micrometer-registry-prometheus` y exponer `/actuator/prometheus` si se requiere.

---

## 🧪 Pruebas de Rendimiento (JMeter)

La tesis utiliza Apache JMeter para simular carga concurrente:

```bash
# Descargar JMeter
wget https://dlcdn.apache.org/jmeter/binaries/apache-jmeter-5.6.3.tgz
tar -xzf apache-jmeter-5.6.3.tgz

# Ejecutar plan de prueba (crear .jmx con hilos, ramp-up, loop)
./apache-jmeter-5.6.3/bin/jmeter -n -t test-plan.jmx -l results.jtl -e -o report/
```

**Parámetros de prueba típicos (según tesis):**
- Hilos concurrentes: 100-500
- Ramp-up: 30-60 segundos
- Duración: 5-10 minutos
- Escenarios mixtos: catálogo (lectura), carrito/pedidos (escritura), autenticación JWT

---

## 📁 Estructura del Proyecto

```
ecommerce-api/
├── .env.example                 # Plantilla variables de entorno
├── .mvn/wrapper/                # Maven Wrapper
├── main.pdf                     # Documento de tesis (57 págs)
├── pom.xml                      # Configuración Maven
├── mvnw / mvnw.cmd              # Wrapper scripts
├── HELP.md                      # Info Spring Boot inicial
├── src/
│   ├── main/
│   │   ├── java/goattwest/ecommerce_api/
│   │   │   ├── EcommerceApiApplication.java
│   │   │   ├── config/          # AdminBootstrap
│   │   │   ├── controller/      # 4 controladores REST
│   │   │   ├── dto/             # DTOs por dominio (auth, carrito, pedido, producto)
│   │   │   ├── entity/          # Entidades JPA
│   │   │   ├── repository/      # Spring Data Repositories
│   │   │   ├── security/        # JWT, SecurityConfig, handlers
│   │   │   └── service/         # Lógica de negocio
│   │   └── resources/
│   │       ├── application.yaml           # Config base (prod)
│   │       ├── application-dev.yaml       # Config desarrollo (Swagger ON)
│   │       ├── application-prod.yaml      # Config producción (logs INFO, errors seguros)
│   │       └── db/migration/V1__e-commerce.sql  # Esquema Flyway
│   └── test/                    # Tests (H2 in-memory)
└── target/                      # Artefactos compilados
```

---

## 📚 Referencias de la Tesis

Este repositorio implementa el servicio web objeto de estudio en:

> **López González, G. A.** (2026). *Análisis comparativo del desempeño y superficie de ataque entre máquinas virtuales y contenedores Docker en el despliegue de servicios web*. Tesis de Experiencia Recepcional. Universidad Veracruzana, Facultad de Estadística e Informática. Director: Dr. Jesús Roberto Méndez Ortiz. Codirector: Dr. José Rafael Rojano Cáceres.

### Capítulos Relevantes

- **Cap. 3.1.3** — Elección de E-Commerce como dominio de prueba
- **Cap. 3.2** — Requerimientos funcionales, rendimiento, interfaz, seguridad
- **Cap. 3.3** — Modelo de datos (ER, diccionario, índices)
- **Cap. 3.4** — Definición de endpoints (paralelo con Shopify API)
- **Cap. 3.5** — **Entornos de despliegue** (especificaciones VM vs Docker, topología de red)

---

## 🛠️ Comandos Útiles

```bash
# Compilar y testear
./mvnw clean verify

# Solo compilar JAR
./mvnw clean package -DskipTests

# Ejecutar en dev con hot reload (necesita spring-boot-devtools)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Ver dependencias
./mvnw dependency:tree

# Limpiar todo
./mvnw clean && rm -rf target/

# Docker: build sin cache
docker build --no-cache -t ecommerce-api:latest .

# Docker: ver uso de recursos
docker stats

# VM: ver estado servicios
systemctl status springboot nginx

# VM: seguir logs en tiempo real
journalctl -u springboot -f --since "5 minutes ago"
```

---

## 📄 Licencia

Proyecto académico para tesis de licenciatura. Uso educativo e investigativo.

---

## 👨‍💻 Autor

**Gustavo Alejandro López González**  
Licenciatura en Ingeniería en Sistemas Computacionales y Tecnologías de la Información  
Universidad Veracruzana — Facultad de Estadística e Informática, Región Xalapa  
Noviembre 2026