# Backend — Kotlin + Ktor + PostgreSQL

## Stack
Kotlin 2.0 · Ktor 3 · Exposed + HikariCP · Flyway · PostgreSQL 16 · Koin (DI) · JWT + BCrypt · Gradle Wrapper 8.10.2 · Docker

## Estructura
```
src/main/kotlin/com/example/backend/
├── Application.kt          # Entry point
├── config/                 # DatabaseConfig, JwtConfig, DatabaseFactory, Koin module
├── plugins/                # Ktor plugins (routing, security, serialization, errors, logging, DI)
├── controllers/            # HTTP layer
├── services/               # Service interfaces
│   └── impl/               # Service implementations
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

## Endpoints
| Método | Ruta | Auth | Descripción |
|---|---|---|---|
| GET | `/api/v1/hello?name=Ana` | — | Saludo |
| GET | `/api/v1/health` | — | Estado de la app y de Postgres |
| POST | `/api/v1/auth/register` | — | Registra usuario y devuelve tokens (201) |
| POST | `/api/v1/auth/login` | — | Devuelve `accessToken` + `refreshToken` |
| POST | `/api/v1/auth/refresh` | — | Renueva tokens con el `refreshToken` |
| GET | `/api/v1/auth/me` | Bearer | Usuario autenticado |

Reglas de contraseña: 8–72 caracteres, al menos una mayúscula, una minúscula y un dígito.

## Insomnia
Importa `docs/insomnia/backend-api.insomnia.json` (Application → Import).
Entornos: **Local** (8080), **Docker Gradle (dev)** (8081), **Production** (privado).
Ejecuta **Register** una vez y luego **Login**: `accessToken` y `refreshToken` se toman automáticamente de la respuesta de Login.

## Variables de entorno
Ver `.env.example`. En producción cambia `JWT_SECRET` (mínimo 32 caracteres): `openssl rand -base64 48`.
