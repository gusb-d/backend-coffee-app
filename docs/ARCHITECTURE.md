# Arquitectura

El backend está organizado **por módulo de negocio** (*package-by-feature*). Cada módulo agrupa todo lo que
necesita (controlador, servicios, modelo, repositorio y DTOs), y lo que comparten varios módulos vive en `common`
y `security`. Así, para entender o cambiar una funcionalidad solo hay que abrir una carpeta.

## Estructura

```
src/main/java/com/example/backend/
├── BackendApplication.java
│
├── common/                     Código compartido por todos los módulos
│   ├── audit/                  AuditableEntity, SoftDeletableEntity, revisión de Envers
│   ├── config/                 JPA Auditing (created_by / updated_by desde el JWT)
│   ├── dto/                    ErrorResponseDto, PageResponseDto
│   ├── exception/              Excepciones de dominio + GlobalExceptionHandler
│   ├── storage/                Archivos: servicio de almacenamiento, detección de tipo, metadata
│   ├── transaction/            Acciones al confirmar o revertir una transacción
│   └── web/                    ApiPaths, PageRequests, log de peticiones
│
├── security/                   Spring Security + JWT
│   ├── config/                 SecurityConfig, JwtConfig, propiedades de JWT y CORS
│   ├── handler/                Respuestas 401 / 403 con el formato de error común
│   ├── jwt/                    Claims, tipos de token y decoders
│   └── CurrentUserProvider     Id del usuario autenticado
│
├── auth/                       Login con proveedores externos y tokens propios
│   ├── config/  controller/  dto/  mapper/  model/
│   ├── provider/               IdentityProviderService + registro
│   │   └── impl/               GoogleIdentityProviderServiceImpl
│   └── service/  service/impl/ AuthService, TokenService
│
├── user/                       Usuarios, identidades vinculadas y rol ADMIN
│   └── config/  dto/  mapper/  model/  repository/  service/  service/impl/
│
├── catalog/                    Catálogos universales (métodos, moliendas, emociones...)
│   ├── controller/             Lectura pública: /catalogs
│   │   └── admin/              Administración: /admin/catalogs/** (rol ADMIN)
│   ├── dto/  filter/  mapper/  model/  repository/
│   └── service/  service/impl/
│
└── system/                     Hello y Health
    └── controller/  dto/  mapper/  model/  service/  service/impl/
```

Los tests replican la misma estructura en `src/test/java`, y las piezas de apoyo (fakes, fixtures) van en `support/`.

## Capas dentro de cada módulo

| Carpeta | Contenido | Puede usar |
|---|---|---|
| `controller/` | Endpoints REST: reciben DTOs, llaman al servicio y responden DTOs | service, mapper, dto |
| `service/` | Interfaces con la lógica de negocio | model, dto |
| `service/impl/` | Implementaciones (`@Service`, transacciones) | repository, model, otros services |
| `repository/` | Spring Data JPA | model |
| `model/` | Entidades JPA, enums y records de dominio | — |
| `dto/` | Records de entrada y salida, con Bean Validation | — |
| `mapper/` | Conversión de modelo a DTO | model, dto |
| `config/` | `@ConfigurationProperties` y beans del módulo | — |

## Reglas

1. **Un módulo no usa el repositorio de otro módulo.** Si `auth` necesita usuarios, llama a
   `user.service.UserAccountService`, no a `UserRepository`.
2. **Los controladores nunca devuelven entidades**, siempre DTOs (`mapper/`).
3. **Todo en inglés y camelCase** en código; los textos visibles (nombres de catálogos) pueden ir en español.
4. **Los datos del usuario siempre se filtran por el usuario autenticado** (`CurrentUserProvider`).
   Un registro ajeno responde 404, no 403.
5. **Los catálogos no se borran**, se desactivan (`is_active = false`).
6. **Las migraciones de Flyway ya aplicadas no se modifican.** Todo cambio de esquema es una migración nueva
   (`V10__...`). Las migraciones se quedan en `src/main/resources/db/migration` aunque el código se mueva.

## Cómo agregar un módulo nuevo

Ejemplo: `recipe` (diario de recetas).

1. Crear `com.example.backend.recipe` con `controller/`, `dto/`, `mapper/`, `model/`, `repository/`,
   `service/` y `service/impl/`.
2. Las entidades extienden `AuditableEntity` (o `SoftDeletableEntity` si tienen baja lógica). Para guardar
   el historial completo, anotar con `@Audited` y crear la tabla `<tabla>_aud` en la migración.
3. Agregar la ruta en `common.web.ApiPaths`.
4. Crear la migración `V<n>__<descripcion>.sql`.
5. Tests en `src/test/java/com/example/backend/recipe/...` y peticiones en la colección de Insomnia.
