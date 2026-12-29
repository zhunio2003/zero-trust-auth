# Variables de entorno

Se definen en `.env`, que se crea copiando [`.env.example`](../../.env.example) y nunca se sube al repositorio.

| Variable | Para qué sirve | Quién la usa |
|---|---|---|
| `POSTGRES_AUTHN_DB`, `POSTGRES_AUTHN_USER`, `POSTGRES_AUTHN_PASSWORD` | Base de datos de usuarios y MFA | postgres-authn, auth-service |
| `POSTGRES_AUTHZ_DB`, `POSTGRES_AUTHZ_USER`, `POSTGRES_AUTHZ_PASSWORD` | Base de datos de políticas ABAC | postgres-authz, authz-service |
| `MONGODB_AUDIT_DB`, `MONGODB_AUDIT_USER`, `MONGODB_AUDIT_PASSWORD` | Base de datos de auditoría | mongodb-auditlog, audit-log-service |
| `MONGODB_ML_DB`, `MONGODB_ML_USER`, `MONGODB_ML_PASSWORD` | Datos de comportamiento para el ML | mongodb-ml, ml-policy-engine |
| `REDIS_PASSWORD` | Contraseña de Redis | redis, auth-service |
| `JWT_PRIVATE_KEY` | Firma los access tokens (PKCS#8, base64 en una línea) | auth-service |
| `JWT_PUBLIC_KEY` | Verifica los access tokens (X.509, base64 en una línea) | auth-service |
| `JWT_ACCESS_TOKEN_EXPIRY` | Duración del access token, 15 minutos por defecto | auth-service |
| `JWT_REFRESH_TOKEN_EXPIRY` | Duración del refresh token | Nadie todavía |
| `KAFKA_BROKER` | Dirección de Kafka | Nadie todavía |
| `GRAFANA_ADMIN_USER`, `GRAFANA_ADMIN_PASSWORD` | Acceso a Grafana | grafana |

El [README](../../README.md) explica cómo generar las claves RSA.

## Lo que todavía no tiene efecto

- **`JWT_ACCESS_TOKEN_EXPIRY`** funciona si ejecutas auth-service directamente. Con Docker Compose no, porque `docker-compose.yml` no se la pasa al contenedor.
- **`JWT_REFRESH_TOKEN_EXPIRY`** se lee en `application.yml`, pero `RefreshTokenService` usa 7 días fijos.
- **`KAFKA_BROKER`** no se usa: `docker-compose.yml` escribe `kafka:9092` directamente.
