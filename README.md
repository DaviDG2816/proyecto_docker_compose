# Proyecto Full-Stack: Spring Boot + MySQL + Nginx (Docker Compose + CI/CD)

**PROMO A.** Taller `Docker Compose – CI – CD`. Proyecto creado desde cero:

- **Backend**: Spring Boot 3.3.5 · **Java 21** · Maven (`test15b/`) · **Maven wrapper** (`mvnw`, `mvnw.cmd`)
- **Frontend**: HTML/JS estático servido por **Nginx** (`frontend_test/`) con **proxy inverso**
- **Base de datos**: **MySQL 8.0** con inicialización (`mysql/init/test.sql`), servicio `mysql-db`
- **Orquestación**: **Docker Compose** (`docker-compose.yml` + `.env`, **dos redes internas**, volúmenes, `restart`)
- **CI/CD**: **GitHub Actions** (`.github/workflows/ci.yml`) · **Docker Hub** · **self-hosted runner**

## Estructura

```
.
├── test15b/                         # Backend Spring Boot (Maven, Java 21)
│   ├── pom.xml
│   ├── Dockerfile                   # multi-stage maven:3.9-eclipse-temurin-21 → eclipse-temurin:21-jre
│   ├── mvnw  mvnw.cmd               # Maven wrapper
│   ├── .mvn/wrapper/maven-wrapper.properties
│   └── src/
│       ├── main/java/com/example/test15b/
│       │   ├── Test15bApplication.java
│       │   ├── model/Prueba.java
│       │   ├── repository/PruebaRepository.java
│       │   └── controller/PruebaController.java   # /saludar /sumar /lista /ping
│       ├── main/resources/application.properties
│       └── test/.../PruebaControllerTest.java
├── frontend_test/                   # Frontend HTML/JS + Nginx
│   ├── index.html app.js nginx.conf Dockerfile
├── mysql/init/test.sql              # CREATE TABLE prueba + INSERT test1/test2
├── docker-compose.yml               # stack local (Promo A)
├── docker-compose.cd.yml            # override CD: image DockerHub + quita build
├── .env.example                     # copiar a .env
├── .github/workflows/ci.yml         # CI/CD
└── .gitignore
```

## Base de datos (`mysql/init/test.sql`)

```sql
CREATE TABLE IF NOT EXISTS prueba (
    pru_id INT AUTO_INCREMENT PRIMARY KEY,
    pru_desc VARCHAR(100) NOT NULL
);
INSERT INTO prueba (pru_desc) VALUES ('test1'), ('test2');
```

## Puertos **Promo A**

| Servicio | Host | Contenedor |
|---|---|---|
| Backend SpringBoot | `8091` | `8080` (`http://localhost:8091`) |
| Frontend Nginx | `8082` | `80` (`http://localhost:8082`) |
| MySQL | `3308` | `3306` |
| proxy Nginx `/lista` `/saludar` `/sumar` `/ping` | `8082` | backend `test15b:8080` |

> El taller indica "dependiendo de la promo revisar puertos"; los valores Promo A provienen de un PDF con imágenes; verifica contra tu guía. Todo es configurable por `.env` (`BACKEND_PORT`, `FRONTEND_PORT`, `MYSQL_PORT`).

## Endpoints del backend

- `GET /saludar` → saludo (modificable para probar CI/CD)
- `GET /sumar?numero1=5&numero2=7` → `12`
- `GET /lista` → `[{"pru_id":1,"pru_desc":"test1"},{"pru_id":2,"pru_desc":"test2"}]`
- `GET /ping` → `pong` (endpoint para "Prueba funciona CD")

## Redes y volúmenes

- `app_net` (frontend ↔ backend), `es_red-data` (backend ↔ mysql-db) *[nombre del taller; verificar]*
- `mysql_data`, `mysql_backup`. `restart: unless-stopped`.

## `.env`

```bash
cp .env.example .env   # ajusta secretos MySQL; .env NO se sube a git
```

## Levantar (local)

```bash
docker compose up -d --build
docker compose config -q
docker compose down -v
# si falla el backend:
cd test15b && .\mvnw.cmd clean package -DskipTests   # necesita JDK 21 en PATH/JAVA_HOME
docker compose down && docker compose build --no-cache && docker compose up -d
```

## Compilar backend

```bash
cd test15b && ./mvnw clean verify     # o  mvn clean verify   (Java 21)
```

## CI/CD (GitHub Actions `.github/workflows/ci.yml`)

On push/PR a `main`/`master` + `workflow_dispatch`:

1. **build-backend**: `./mvnw -B clean verify`, Temurin **JDK 21**.
2. **frontend**: valida `index.html`/`app.js`/`nginx.conf`/`Dockerfile`.
3. **docker**: `docker compose config`, `build`, `up`, smoke tests (`/lista` `test1`, `/saludar`, `/sumar`, `/ping`, Nginx, puertos Promo A), teardown.
4. **publish** (push a main): imagen backend → **Docker Hub** `${DOCKER_USERNAME}/backend-spring:latest` (+SHA). Requiere secrets `DOCKER_USERNAME` + `DOCKER_TOKEN`.
5. **deploy** (`runs-on: self-hosted`, Windows): `docker login`, `docker compose -f docker-compose.yml -f docker-compose.cd.yml down/pull/up -d`.

### Git (flujo del taller)

```bash
git init && git branch -M main
git add . && git commit -m "Primer version docker compose"
git remote add origin https://github.com/<usuario>/docker-ci-cd.git
git push -u origin main
# commits siguientes: "Agregar workflow CI" · "Agregar publicaciones Docker Hub" · "Agregar despliegue automatico backend" · "Prueba funciona CD"
```

### Docker Hub + secrets (Parte CD)

1. Docker Hub: cuenta pública + repo **`backend-spring`** (Promo A) + **Personal Access token** `dckr_pat_...`.
2. GitHub repo → Settings → Secrets and variables → Actions:
   - `DOCKER_USERNAME` = usuario Docker Hub
   - `DOCKER_TOKEN` = token `dckr_pat_...`
3. (CD) imagen `kel2md/backend-spring:latest` (ejemplo del taller) en vez de `build`.

### Self-hosted runner Windows (Continuous Deployment)

1. GitHub repo → Settings → Actions → Runners → **New self-hosted runner → Windows**.
2. Crear `C:\actions-runner`; **PowerShell como administrador**.
3. `Get-ExecutionPolicy -List`; `LocalMachine` = `RemoteSigned`, si no `Set-ExecutionPolicy RemoteSigned`.
4. Pegar comandos `Invoke-WebRequest…`, `Add-Type…`, `.\config.cmd …`, `enter enter enter… Y`; `.\run.cmd`.
5. Verificar runner; servicio de Windows con logon **Cuenta sistema local (Local System)**; la máquina necesita **Docker** + repo.
