# E-Commerce API

Servicio web de E-Commerce RESTful desarrollado con **Spring Boot 4.2.0** y **Java 21** como parte de una tesis de investigación para comparar el desempeño y la superficie de ataque entre máquinas virtuales y contenedores Docker.

Esta API implementa un sistema completo de comercio electrónico con las siguientes funcionalidades:

- **Gestión de identidad**: Registro y autenticación de usuarios con JWT
- **Catálogo de productos**: CRUD de productos con filtros y paginación
- **Carrito de compras**: Gestión de artículos por usuario autenticado
- **Procesamiento de pedidos**: Conversión de carrito a pedido con descuento de stock atómico

La API está diseñada siguiendo como referencia el diseño de la **API de Shopify** y cumple con los requerimientos funcionales, de rendimiento, de interfaz externa y restricciones tecnológicas definidos en la tesis.

## Arquitectura y Stack Tecnológico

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
| `dev` | Desarrollo local con `.env` | Habilitado en `/swagger-ui.html` |
| `prod` | Producción (VM o Docker) | Deshabilitado (seguridad) |

---

## Endpoints de la API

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

## Variables de Entorno Requeridas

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

## Despliegue Local (Desarrollo)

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

## Despliegue en Máquina Virtual (VM Nativa)

> **Nota**: Esta sección refleja el despliegue real documentado en la bitácora. Se crearon **dos VMs idénticas** en VirtualBox 7.x: una para despliegue nativo (**vm-nativa**) y otra para Docker (**vm-docker**).

### Especificaciones de la VM (Idénticas para ambas)

| Recurso | Especificación Real (Bitácora) |
|---------|----------------|
| **vCPU** | 4 núcleos, 100% execution cap, PAE/NX, **Nested VT-x/AMD-V habilitado** |
| **RAM** | **7168 MB (7 GB)** — no 8 GB |
| **Almacenamiento** | **40 GB VDI, asignación dinámica** ("Reservado dinámicamente" en español) |
| **Audio** | **Deshabilitado** (servidor solo consola) |
| **USB** | **Deshabilitado** |
| **Red** | **Adaptador Puente (Bridged Adapter)**, modo promiscuo "Permitir todo" — cada VM obtiene IP propia en la LAN |
| **SO** | **Debian 13.8.0 (Trixie) minimal**, netinst ISO, **sin entorno gráfico**, solo *SSH server* y *Utilidades estándar del sistema* |
| **Hostname** | `vm-nativa` / `vm-docker` |
| **Usuario SO** | `goatt` (creado durante la instalación) |
| **Java** | **Eclipse Temurin 21.0.13.1 LTS** (repo Adoptium) |
| **JVM** | `-Xms2g -Xmx3g -XX:MaxMetaspaceSize=512m -XX:+UseG1GC -XX:MaxGCPauseMillis=100` |
| **NGINX** | **1.26+ desde repo oficial nginx.org** (pinning prioridad 900) |
| **Firewall** | **UFW** (default deny incoming, allow outgoing; puertos 22, 80, 443) |
| **Base de Datos** | Azure Database for PostgreSQL Flexible Server (TLS 1.2+) |

### 1. Crear la VM en VirtualBox

**Nombre**: `DEBIAN NATIVO` (o `DEBIAN DOCKERIZADO` para la segunda)

1. **General**: Linux → Debian (64-bit), **sin instalación desatendida**
2. **Sistema → Placa base**: RAM **7168 MB**, orden de arranque: disquete, óptico, disco
3. **Sistema → Procesador**: **4 CPU**, execution cap 100%, ✅ PAE/NX, ✅ **Nested VT-x/AMD-V**
4. **Almacenamiento**: Nuevo disco **VDI 40 GB**, **asignación dinámica** ("Reservado dinámicamente")
5. **Audio**: Deshabilitar controlador
6. **USB**: Deshabilitar controlador
7. **Red → Adaptador 1**: **Adaptador Puente (Bridged Adapter)**, interfaz física del host, **modo promiscuo: Permitir todo**
8. **Almacenamiento → Controlador IDE**: Montar `debian-13.8.0-amd64-netinst.iso` como unidad óptica; disco VDI en controlador SATA (AHCI)

### 2. Instalar Debian 13 (Idéntico en ambas VMs)

1. Arrancar desde ISO → **Install** (modo texto)
2. Idioma: **Spanish - Español**
3. **Hostname**: `vm-nativa` (primera VM) / `vm-docker` (segunda VM)
4. Particionado: **Guiado - utilizar todo el disco** → disco virtual (sda ~42.9 GB) → **Todos los ficheros en una partición**
5. Mirror: **México** → `deb.debian.org` → sin proxy
6. **popularity-contest**: **No**
7. Selección de software: **Desmarcar entornos gráficos**, dejar solo ✅ **SSH server** y ✅ **Utilidades estándar del sistema**
8. GRUB: **Sí** → dispositivo `/dev/sda`
9. Reiniciar, login en tty1 con usuario `goatt`
10. Desde host: `ssh goatt@<IP_VM>` → `sudo apt update && sudo apt upgrade -y`
11. Herramientas base:
    ```bash
    sudo apt install -y curl wget gnupg2 ca-certificates lsb-release apt-transport-https htop net-tools ufw
    ```

### 3. Configurar Firewall (UFW) — **Ambas VMs**

```bash
sudo ufw default deny incoming
sudo ufw default allow outgoing
sudo ufw allow 22/tcp   # SSH
sudo ufw allow 80/tcp   # HTTP
sudo ufw allow 443/tcp  # HTTPS
sudo ufw enable
sudo ufw status verbose
```

---

### 3. Despliegue Nativo (vm-nativa)

#### 3.1 Instalar Java 21 (Eclipse Temurin) — repo Adoptium

```bash
sudo mkdir -p /etc/apt/keyrings
wget -O - https://packages.adoptium.net/artifactory/api/gpg/key/public | gpg --dearmor | sudo tee /etc/apt/keyrings/adoptium.gpg > /dev/null
echo "deb [signed-by=/etc/apt/keyrings/adoptium.gpg] https://packages.adoptium.net/artifactory/deb $(lsb_release -cs) main" | sudo tee /etc/apt/sources.list.d/adoptium.list
sudo apt update && sudo apt install -y temurin-21-jdk

# Verificar
java -version
# openjdk version "21.0.13" 2024-... (Eclipse Temurin)
```

#### 3.2 Instalar NGINX 1.26+ — repo oficial nginx.org con pinning

```bash
# Llave y repo oficial
curl -fsSL https://nginx.org/keys/nginx_signing.key | gpg --dearmor | sudo tee /etc/apt/keyrings/nginx.gpg > /dev/null
echo "deb [signed-by=/etc/apt/keyrings/nginx.gpg] http://nginx.org/packages/debian $(lsb_release -cs) nginx" | sudo tee /etc/apt/sources.list.d/nginx.list

# Pinning prioridad 900 para preferir repo oficial sobre Debian
cat << 'EOF' | sudo tee /etc/apt/preferences.d/99nginx
Package: *
Pin: origin nginx.org
Pin-Priority: 900
EOF

sudo apt update && sudo apt install -y nginx
nginx -v  # nginx version: nginx/1.26.x
```

#### 3.3 Desplegar la aplicación

```bash
# Directorio de despliegue
sudo mkdir -p /opt/api-ecommerce
sudo chown -R goatt:goatt /opt/api-ecommerce

# Desde tu máquina local (build), transferir JAR:
# scp target/ecommerce-api-0.0.1-SNAPSHOT.jar goatt@192.168.100.41:/opt/api-ecommerce/app.jar

# En la VM: mover y permisos
sudo mv /home/goatt/app.jar /opt/api-ecommerce/app.jar
sudo chown www-data:www-data /opt/api-ecommerce/app.jar
sudo chmod 500 /opt/api-ecommerce/app.jar
ls -la /opt/api-ecommerce/
```

#### 3.4 Variables de entorno (systemd)

```bash
sudo cat > /etc/api-ecommerce.env << 'EOF'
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

sudo chmod 600 /etc/api-ecommerce.env
sudo chown root:root /etc/api-ecommerce.env
```

#### 3.5 Servicio systemd (usuario www-data)

```bash
sudo cat > /etc/systemd/system/springboot.service << 'EOF'
[Unit]
Description=E-Commerce API Spring Boot
After=network.target nginx.service
Wants=network.target

[Service]
Type=simple
User=www-data
Group=www-data
WorkingDirectory=/opt/api-ecommerce
EnvironmentFile=/etc/api-ecommerce.env
ExecStart=/usr/bin/java $JAVA_OPTS -jar app.jar
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal
SyslogIdentifier=ecommerce-api

# Seguridad básica
NoNewPrivileges=true
PrivateTmp=true
ProtectSystem=strict
ProtectHome=true
ReadWritePaths=/opt/api-ecommerce

[Install]
WantedBy=multi-user.target
EOF

sudo systemctl daemon-reload
sudo systemctl enable springboot
sudo systemctl start springboot
sudo systemctl status springboot
journalctl -u springboot -f  # Ver logs en tiempo real
```

#### 3.6 Configurar NGINX como proxy inverso (conf.d)

```bash
sudo cat > /etc/nginx/conf.d/api.conf << 'EOF'
# Límite de cuerpo de petición
client_max_body_size 1m;

# Bloquear actuator desde el exterior
location = /actuator/ {
    return 404;
}
location ~ ^/actuator/ {
    return 404;
}

server {
    listen 80;
    server_name _;

    # Métodos permitidos en la API
    location /api/ {
        limit_except GET POST PUT DELETE { deny all; }

        proxy_pass http://127.0.0.1:8080;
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

    # Rechazar cualquier otra ruta
    location / {
        return 404;
    }
}
EOF

sudo nginx -t
sudo systemctl enable nginx
sudo systemctl reload nginx
```

#### 3.7 Verificar despliegue nativo

```bash
# Health check directo
curl http://127.0.0.1:8080/actuator/health

# A través de NGINX (puerto 80)
curl http://localhost/actuator/health

# Desde host (IP real de la VM nativa: 192.168.100.41)
curl http://192.168.100.41/api/productos
# O en navegador: http://192.168.100.41/api/productos
```

---

### 4. Despliegue con Docker (vm-docker)

#### 4.1 Instalar Docker Engine — repo oficial Docker

```bash
# Llave GPG oficial
sudo mkdir -p /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/debian/gpg | gpg --dearmor | sudo tee /etc/apt/keyrings/docker.gpg > /dev/null
sudo chmod a+r /etc/apt/keyrings/docker.gpg

# Repo oficial
echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/debian $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list

sudo apt update && sudo apt install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# Habilitar e iniciar
sudo systemctl enable docker --now

# Usuario sin sudo para docker
sudo usermod -aG docker $USER
newgrp docker  # o cerrar y abrir sesión

# Verificar
docker version
docker compose version
```

#### 4.2 Preparar directorio y transferir artefacto

```bash
mkdir -p /opt/api-docker
cd /opt/api-docker

# Desde tu máquina local:
# scp target/ecommerce-api-0.0.1-SNAPSHOT.jar goatt@192.168.100.43:/opt/api-docker/app.jar
```

#### 4.3 Dockerfile (eclipse-temurin:21-jre)

```dockerfile
# /opt/api-docker/Dockerfile
FROM eclipse-temurin:21-jre

WORKDIR /app
COPY app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### 4.4 NGINX config para Docker (nginx.conf)

```nginx
# /opt/api-docker/nginx.conf
events {
    worker_connections 1024;
}

http {
    include /etc/nginx/mime.types;
    default_type application/octet-stream;

    client_max_body_size 1m;

    # Bloquear actuator
    location = /actuator/ { return 404; }
    location ~ ^/actuator/ { return 404; }

    upstream springboot_backend {
        server springboot:8080;
        keepalive 32;
    }

    server {
        listen 80;
        server_name _;

        location /api/ {
            limit_except GET POST PUT DELETE { deny all; }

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

        location / {
            return 404;
        }
    }
}
```

#### 4.5 Variables de entorno (.env)

```bash
# /opt/api-docker/.env
DB_URL=jdbc:postgresql://<host>.postgres.database.azure.com:5432/ecommerce?sslmode=require
DB_USER=app_ecommerce
DB_PASSWORD=<tu_contraseña>
JWT_SECRET=<secreto-largo-y-aleatorio>
JWT_EXPIRATION_SECONDS=3600
ADMIN_EMAIL=admin@example.com
ADMIN_PASSWORD=<contraseña_admin>
SPRING_PROFILES_ACTIVE=prod
JAVA_TOOL_OPTIONS=-Xms2g -Xmx3g -XX:MaxMetaspaceSize=512m -XX:+UseG1GC -XX:MaxGCPauseMillis=100

chmod 600 .env
```

> **Nota**: En contenedores se usa `JAVA_TOOL_OPTIONS` (estándar) en lugar de `JAVA_OPTS`.

#### 4.6 Docker Compose

```yaml
# /opt/api-docker/docker-compose.yml
services:
  springboot:
    build: .
    container_name: api-springboot
    env_file: .env
    expose:
      - "8080"
    restart: unless-stopped
    networks:
      - backend_net

  nginx:
    image: nginx:alpine
    container_name: api-nginx
    ports:
      - "80:80"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf:ro
    depends_on:
      - springboot
    restart: unless-stopped
    networks:
      - backend_net

networks:
  backend_net:
    driver: bridge
    name: backend_net
```

#### 4.7 Levantar y verificar

```bash
cd /opt/api-docker
ls -la  # Verificar: app.jar, Dockerfile, docker-compose.yml, nginx.conf, .env

docker compose up -d --build
docker compose ps
# Ambos contenedores Up, puerto 80 mapeado

docker compose logs -f springboot
# Confirmar: JVM options tomadas, perfil prod, arranque sin errores

# Desde host (IP real VM Docker: 192.168.100.43)
curl http://192.168.100.43/api/productos
# O en navegador: http://192.168.100.43/api/productos
```

---

## Comprobación de Despliegue (Resumen Real)

| Entorno | VM IP | Usuario SO | Dir. Despliegue | Usuario Servicio | Test Realizado |
|---------|-------|------------|-----------------|------------------|----------------|
| **Nativo** | `192.168.100.41` | `goatt` | `/opt/api-ecommerce/` | `www-data` | `curl http://192.168.100.41/api/productos` ✅ |
| **Docker** | `192.168.100.43` | `goatt` | `/opt/api-docker/` | contenedor | `curl http://192.168.100.43/api/productos` ✅ |

Ambos despliegues respondieron correctamente sirviendo el catálogo de productos (100 productos de prueba cargados vía Flyway seed).

---

## Monitoreo y Observabilidad

### Actuator Endpoints (Solo `/health` expuesto en prod)

```bash
# Nativo
curl http://localhost:8080/actuator/health      # Directo
curl http://localhost/actuator/health           # Vía NGINX

# Docker
curl http://localhost/actuator/health           # Vía NGINX (puerto 80)
docker compose exec springboot curl localhost:8080/actuator/health  # Interno
```

### Logs

| Entorno | Aplicación | NGINX |
|---------|------------|-------|
| **VM Nativa** | `journalctl -u springboot -f` | `tail -f /var/log/nginx/access.log` |
| **Docker** | `docker compose logs -f springboot` | `docker compose logs -f nginx` |

### Métricas JVM (JMX/Prometheus opcional)

Añadir dependencia `micrometer-registry-prometheus` y exponer `/actuator/prometheus` si se requiere.

---

## Estructura del Proyecto

```
ecommerce-api/
├── .env.example                 # Plantilla variables de entorno
├── .mvn/wrapper/                # Maven Wrapper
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

## Referencia: Diferencias Clave vs. Especificación Teórica (Tesis Sección 3.5)

| Aspecto | Tesis / Plan Inicial | **Despliegue Real (Bitácora)** |
|---------|---------------------|--------------------------------|
| **RAM VM** | 8 GB | **7 GB (7168 MB)** |
| **Red VM** | NAT + port-forward | **Bridged Adapter** (IP propia en LAN) |
| **Audio/USB** | No especificado | **Deshabilitados** |
| **Usuario SO** | root / nuevo usuario | **`goatt`** (instalador) |
| **Usuario Servicio** | `springboot` (nuevo) | **`www-data`** (existente) |
| **Dir. App** | `/opt/ecommerce-api/` | **`/opt/api-ecommerce/` / `/opt/api-docker/`** |
| **JAR Permissions** | 640 (owner: springboot) | **500** (owner: www-data) |
| **Env File** | `/etc/ecommerce-api.env` | **`/etc/api-ecommerce.env` / `.env`** |
| **NGINX Install** | `apt install nginx` (Debian repo) | **Repo oficial nginx.org + pinning 900** |
| **NGINX Config** | `/etc/nginx/nginx.conf` completo | **`/etc/nginx/conf.d/api.conf`** (modular) |
| **NGINX Hardening** | Básico | **client_max_body_size 1m, bloqueo /actuator/, limit_except en /api/** |
| **Firewall** | No especificado | **UFW** (deny incoming, allow 22/80/443) |
| **Docker Install** | Debian repo | **Repo oficial Docker (docker-ce, containerd, buildx, compose)** |
| **Docker Base Image** | `eclipse-temurin:21-jre-alpine` | **`eclipse-temurin:21-jre`** (Debian-based) |
| **JVM Env en Docker** | `JAVA_OPTS` | **`JAVA_TOOL_OPTIONS`** |
| **Nested VT-x** | Requerido, problematic en Win 11 24H2 | **Habilitado y funcional en VirtualBox 7.2.22** |

---

## Licencia / Autor

**Autor**: Gustavo López González  
**Proyecto**: Tesis de investigación — Comparativa VM vs. Docker para API E-Commerce  
**Stack**: Spring Boot 4.2, Java 21, PostgreSQL, NGINX, Docker, Debian 13