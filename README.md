# Backend — Kotlin + Ktor + PostgreSQL

## Stack
Kotlin 2.0 · Ktor 3 · Exposed + HikariCP · Flyway · PostgreSQL 16 · Koin (DI) · Google Sign-In + JWT · Gradle Wrapper 8.10.2 · Docker

## Estructura
```
src/main/kotlin/com/example/backend/
├── Application.kt          # Entry point
├── config/                 # DatabaseConfig, JwtConfig, DatabaseFactory, Koin module
├── plugins/                # Ktor plugins (routing, security, serialization, errors, logging, DI)
├── controllers/            # HTTP layer
├── services/               # Service interfaces
│   └── impl/               # Service implementations
├── registries/             # Identity provider registry
├── repositories/           # Repository interfaces
│   └── impl/               # Exposed implementations
├── database/tables/        # Exposed table definitions
├── models/                 # Domain models
├── dtos/                   # Request/response DTOs
├── mappers/                # Model <-> DTO / ResultRow conversion
├── validators/             # Request validation
├── security/               # JWT claims and token types
└── exceptions/             # Domain exceptions
src/main/resources/db/migration/   # Flyway SQL migrations (V1__..., V2__...)
docs/insomnia/                     # Insomnia collection
docs/tools/google-login.html       # Google sign-in tester
```

## Primer arranque
```bash
cp .env.example .env
```

### Opción A: todo en Docker (imagen de producción)
```bash
docker compose up --build              # API en http://localhost:8080
```

### Opción B: Gradle dentro de Docker (sin JDK ni Gradle local)
```bash
docker compose up -d postgres
docker compose run --rm gradle test                       # tests
docker compose run --rm gradle build                      # build
docker compose run --rm --service-ports gradle run        # API en http://localhost:8081
```

### Opción C: local con el wrapper (requiere JDK 21)
```bash
docker compose up -d postgres
./gradlew run                          # API en http://localhost:8080
```

Las migraciones de Flyway se aplican automáticamente al arrancar.

## Autenticación
No se guardan contraseñas: la identidad la verifica un proveedor externo y el backend emite sus propios JWT.
Un usuario puede tener varias identidades (`user_identities`), así que agregar Microsoft, Apple, etc. solo requiere
una nueva implementación de `IdentityProviderService` y registrarla en `AppModule`.

Flujo: el frontend obtiene un **ID token** de Google → `POST /api/v1/auth/login/google` → el backend valida firma,
audiencia, expiración, email verificado y (opcional) dominio de Workspace → crea o vincula al usuario → devuelve tokens.

### Configurar Google
1. En [Google Cloud Console](https://console.cloud.google.com/apis/credentials) crea un proyecto y configura la
   pantalla de consentimiento de OAuth.
2. Crea credenciales **OAuth client ID** de tipo **Web application**.
3. En *Authorized JavaScript origins* agrega los orígenes de tu frontend, por ejemplo `http://localhost`,
   `http://localhost:5500` (tester) y `http://localhost:5173`.
4. Copia el Client ID a `GOOGLE_CLIENT_ID` en `.env`. El *client secret* no es necesario para este flujo.
5. Opcional: `GOOGLE_ALLOWED_DOMAINS=tuempresa.com` para aceptar solo cuentas de ese Workspace.

### Probar sin frontend
```bash
python3 -m http.server 5500 --directory docs/tools
# abre http://localhost:5500/google-login.html
```
La página carga el Client ID desde `/auth/providers`, inicia sesión con Google, llama al backend y te deja copiar
el ID token o el access token.

## Endpoints
| Método | Ruta | Auth | Descripción |
|---|---|---|---|
| GET | `/api/v1/hello?name=Ana` | — | Saludo |
| GET | `/api/v1/health` | — | Estado de la app y de Postgres |
| GET | `/api/v1/auth/providers` | — | Proveedores habilitados y su Client ID público |
| POST | `/api/v1/auth/login/{provider}` | — | Login con `{"idToken": "..."}` (hoy: `google`) |
| POST | `/api/v1/auth/refresh` | — | Renueva tokens con el `refreshToken` |
| GET | `/api/v1/auth/me` | Bearer | Usuario autenticado |

## Insomnia
Importa `docs/insomnia/backend-api.insomnia.json` (Application → Import).
Entornos: **Local** (8080), **Docker Gradle (dev)** (8081), **Production** (privado).
Pega un ID token de Google en la variable `googleIdToken` y ejecuta **Login with Google**:
`accessToken` y `refreshToken` se toman automáticamente de su respuesta.

## Variables de entorno
Ver `.env.example`. En producción cambia `JWT_SECRET` (mínimo 32 caracteres): `openssl rand -base64 48`.
