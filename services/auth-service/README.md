# auth-service

Registro, login con segundo factor y ciclo de vida de los tokens. Java 21 y Spring Boot, en el puerto 8081.

## Estructura

Paquete base: `com.mazr.zerotrust.authservice`

| Paquete | Contenido |
|---|---|
| `controller` | Endpoints HTTP |
| `service` | Lógica de negocio: registro, login, TOTP, WebAuthn, tokens y sesiones |
| `security` | Filtro y validador de JWT |
| `config` | Reglas de Spring Security y carga de las claves RSA |
| `repository` | Acceso a PostgreSQL |
| `event` | Publicación de eventos |
| `exception` | Excepciones propias y su traducción a códigos HTTP |
| `model` | DTOs, entidades y eventos |

## Dependencias

- **PostgreSQL:** usuarios y credenciales MFA. El esquema está en [`init.sql`](../../infra/db/postgres-authn/init.sql). Hibernate solo lo valida, no lo crea.
- **Redis:** sesiones MFA, challenges de WebAuthn, refresh tokens y blacklist.

## Comandos

Desde la raíz del repositorio:

```bash
./gradlew :services:auth-service:test
./gradlew :services:auth-service:checkstyleMain :services:auth-service:checkstyleTest
```

Los tests no necesitan Docker: usan H2 y simulan Redis.

## Más información

- [Endpoints](../../docs/api/AUTH_SERVICE_API.md)
- [Eventos](../../docs/events/AUTH_EVENTS.md)
- [Variables de entorno](../../docs/configuration/ENVIRONMENT_VARIABLES.md)
- [Decisiones de arquitectura](../../docs/adr/README.md)
- [Diagramas](../../docs/diagrams/README.md)
