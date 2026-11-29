# Backend — Spring Boot + PostgreSQL

## Stack
Java 21 · Spring Boot 4 · Spring Web MVC · Spring Data JPA (Hibernate) · Flyway · PostgreSQL 16 ·
Spring Security (OAuth2 Resource Server + JWT) · Google Sign-In · Lombok · Gradle Wrapper 8.14 · Docker

## Estructura
```
src/main/java/com/example/backend/
├── BackendApplication.java   # Entry point
├── config/                   # @ConfigurationProperties, SecurityConfig, JwtConfig
├── security/                 # JWT claims, decoders, 401/403 handlers
├── filters/                  # Request logging
├── files/                    # File type detection, uploads, transaction callbacks
├── controllers/              # REST controllers (HTTP layer)
│   └── admin/                # Admin-only catalog management
├── services/                 # Service interfaces
│   └── impl/                 # Service implementations
├── repositories/             # Spring Data JPA repositories
│   └── specifications/       # Dynamic filters (JPA Criteria)
├── registries/               # Identity provider registry
├── models/                   # JPA entities, enums and domain records
│   ├── audit/                # AuditableEntity, SoftDeletableEntity, Envers revision
│   └── catalogs/             # Catalog entities (brew methods, grind sizes, emotions...)
├── dtos/                     # Request/response records (with Bean Validation)
├── mappers/                  # Model -> DTO conversion
└── exceptions/               # Domain exceptions + GlobalExceptionHandler
src/main/resources/
├── application.yml
└── db/migration/             # Flyway SQL migrations (V1__..., V2__...)
docs/insomnia/                # Insomnia collection
docs/tools/google-login.html  # Google sign-in tester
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
docker compose run --rm --service-ports gradle bootRun    # API en http://localhost:8081
```

### Opción C: local con el wrapper (requiere JDK 21)
```bash
docker compose up -d postgres
./gradlew bootRun                      # API en http://localhost:8080
```

Flyway aplica las migraciones al arrancar y Hibernate valida (`ddl-auto: validate`) que las entidades
coincidan con el esquema. Los cambios de base de datos siempre se hacen con una nueva migración.

## Autenticación
No se guardan contraseñas: la identidad la verifica un proveedor externo y el backend emite sus propios JWT
(firmados con `JWT_SECRET`, validados por Spring Security como *resource server*).
Un usuario puede tener varias identidades (`user_identities`). Para agregar Microsoft, Apple, etc. basta con
una nueva clase `@Service` que implemente `IdentityProviderService`: Spring la descubre y el registro la expone.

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

## Endpoints
| Método | Ruta | Auth | Descripción |
|---|---|---|---|
| GET | `/api/v1/hello?name=Ana` | — | Saludo |
| GET | `/api/v1/health` | — | Estado de la app y de Postgres |
| GET | `/api/v1/auth/providers` | — | Proveedores habilitados y su Client ID público |
| POST | `/api/v1/auth/login/{provider}` | — | Login con `{"idToken": "..."}` (hoy: `google`) |
| POST | `/api/v1/auth/refresh` | — | Renueva tokens con el `refreshToken` |
| GET | `/api/v1/auth/me` | Bearer | Usuario autenticado |
| GET | `/api/v1/catalogs` | Bearer | Todos los catálogos activos en una respuesta (con ETag) |
| GET | `/api/v1/catalogs/{catalog}` | Bearer | Un catálogo: `brew-methods`, `grind-sizes`, `units`, `roast-levels`, `coffee-processes`, `filter-types`, `milk-types`, `emotions` |
| GET/POST | `/api/v1/admin/catalogs/{catalog}` | ADMIN | Listar (incluye inactivos) / crear |
| GET/PUT | `/api/v1/admin/catalogs/{catalog}/{id}` | ADMIN | Detalle / actualizar |
| DELETE | `/api/v1/admin/catalogs/{catalog}/{id}` | ADMIN | Desactivar (baja lógica) |
| PATCH | `/api/v1/admin/catalogs/{catalog}/{id}/activate` | ADMIN | Reactivar |
| GET | `/api/v1/equipment` | Bearer | Mi equipo, paginado (`status`, `search`, `page`, `size`, `sort`) |
| GET/PUT/DELETE | `/api/v1/equipment/{id}` | Bearer | Detalle / actualizar / eliminar con sus archivos |
| POST | `/api/v1/equipment` | Bearer | Crear (201 + `Location`) |
| PUT/GET/DELETE | `/api/v1/equipment/{id}/files/{type}` | Bearer | Subir (`multipart/form-data`, parte `file`) / descargar / eliminar archivo |

`{type}`: `image` (JPEG/PNG/WebP), `invoice` (PDF, XML de CFDI o imagen), `purchase-photo` (JPEG/PNG/WebP). Máximo 10 MB.
El tipo real se detecta por el contenido del archivo, no por la extensión.

Todos los errores tienen el mismo formato:
```json
{ "status": 400, "error": "Bad Request", "message": "Validation failed",
  "details": { "idToken": "ID token is required" }, "timestamp": "..." }
```

## Datos por usuario y administración
- Cada usuario solo ve lo que registró: las consultas siempre filtran por el usuario del token. Un registro de otro
  usuario responde **404** (no 403), para no revelar que existe.
- Los **catálogos** son valores predeterminados para todos. Se administran en `/api/v1/admin/catalogs/**` con rol
  **ADMIN**: agrega tu email a `ADMIN_EMAILS`, reinicia y vuelve a iniciar sesión. Los valores no se borran, se
  desactivan, para que los registros que ya los usan sigan funcionando.

## Auditoría
- Todas las tablas tienen `created_at`, `updated_at`, `created_by` y `updated_by`, llenados automáticamente con el
  usuario del token (vacío = sistema, por ejemplo los datos iniciales de Flyway).
- Los catálogos y el equipo guardan su **historial completo** con Hibernate Envers: cada cambio queda en
  `<tabla>_aud` y `audit_revisions` registra quién (id y email), cuándo y desde qué IP.

## Archivos
Los archivos se guardan fuera de la base de datos, en `STORAGE_LOCAL_PATH` (en Docker, el volumen `app-storage`).
La tabla solo guarda su metadata (ruta interna, tipo, nombre y tamaño). `StorageService` es una interfaz:
para producción se puede cambiar por S3/MinIO sin tocar el resto del código.

## Insomnia
Importa `docs/insomnia/backend-api.insomnia.json` (Application → Import).
Entornos: **Local** (8080), **Docker Gradle (dev)** (8081), **Production** (privado).
Pega un ID token de Google en la variable `googleIdToken` y ejecuta **Login with Google**:
`accessToken` y `refreshToken` se toman automáticamente de su respuesta.

## Tests
```bash
./gradlew test        # o: docker compose run --rm gradle test
```

## Variables de entorno
Ver `.env.example`. En producción cambia `JWT_SECRET` (mínimo 32 caracteres): `openssl rand -base64 48`.
