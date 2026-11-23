# Backend — Kotlin + Ktor + PostgreSQL

## Stack
Kotlin 2.0 · Ktor 3 · Exposed + HikariCP · PostgreSQL 16 · Koin (DI) · Gradle (Kotlin DSL + version catalog) · Docker

## Estructura
```
src/main/kotlin/com/example/backend/
├── Application.kt          # Entry point
├── config/                 # DatabaseConfig, DatabaseFactory, Koin modules
├── plugins/                # Ktor plugins (routing, serialization, errors, logging, DI)
├── controllers/            # HTTP layer (routes)
├── services/               # Service interfaces
│   └── impl/               # Service implementations
├── models/                 # Domain models
├── dtos/                   # Request/response DTOs
├── mappers/                # Model <-> DTO conversion
└── exceptions/             # Domain exceptions
```

## Primer arranque
```bash
cp .env.example .env
gradle wrapper --gradle-version 8.10.2   # solo la primera vez
```

### Opción A: todo en Docker
```bash
docker compose up --build
```

### Opción B: solo Postgres en Docker, app local
```bash
docker compose up -d postgres
./gradlew run
```

## Endpoints
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/v1/hello` | `{"message":"Hello, World!", ...}` |
| GET | `/api/v1/hello?name=Ana` | `{"message":"Hello, Ana!", ...}` |
| GET | `/api/v1/health` | Estado de la app y de la conexión a Postgres |

## Tests
```bash
./gradlew test
```
