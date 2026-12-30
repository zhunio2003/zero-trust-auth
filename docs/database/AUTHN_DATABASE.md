# Base de datos de autenticación

PostgreSQL, contenedor `postgres-authn`. La crea [`init.sql`](../../infra/db/postgres-authn/init.sql) y solo la usa auth-service. El dibujo está en el [modelo de datos](../diagrams/README.md).

Todas las claves primarias son UUID y todas las fechas guardan la zona horaria.

## `users`

| Columna | Tipo | Notas |
|---|---|---|
| `id` | UUID | Viaja en el access token como `sub` |
| `email` | VARCHAR(255) | Único |
| `password_hash` | VARCHAR(255) | Nunca la contraseña original |
| `role` | VARCHAR(50) | Viaja en el access token |
| `department` | VARCHAR(100) | Viaja en el access token |
| `enabled` | BOOLEAN | Estado de la cuenta, `TRUE` por defecto |
| `created_at` | TIMESTAMPTZ | La pone Hibernate |

## `totp_credentials`

| Columna | Tipo | Notas |
|---|---|---|
| `id` | UUID | |
| `user_id` | UUID | Apunta a `users.id` |
| `secret` | VARCHAR(255) | Secreto compartido con la app de autenticación |
| `verified` | BOOLEAN | Pasa a `TRUE` cuando el usuario confirma su primer código |
| `created_at`, `updated_at` | TIMESTAMPTZ | Las pone la entidad |

## `webauthn_credentials`

| Columna | Tipo | Notas |
|---|---|---|
| `id` | UUID | |
| `user_id` | UUID | Apunta a `users.id` |
| `credential_id` | VARCHAR(255) | Identificador que da el dispositivo |
| `public_key` | BYTEA | Clave pública EC. La privada no sale del dispositivo |
| `sign_count` | BIGINT | Debe crecer en cada uso; si no, se rechaza |
| `device_name` | VARCHAR(100) | Admite `NULL` en la tabla, pero la entidad lo exige |
| `created_at` | TIMESTAMPTZ | La pone la entidad |

## Al borrar un usuario

`ON DELETE CASCADE` borra también sus credenciales TOTP y WebAuthn. Sus claves en Redis no se borran: caducan solas.

## Al cambiar una tabla

Cambia `init.sql` y la entidad JPA en el mismo commit. Hibernate compara ambas al arrancar (`ddl-auto: validate`) y detiene el servicio si falta una tabla o una columna, o si un tipo no coincide. La guía para no perder datos está en [infraestructura](../../infra/README.md).
