# Problemas frecuentes

## Al arrancar auth-service

| Síntoma | Causa | Solución |
|---|---|---|
| `UnknownHostException: postgres-authn` | Se ejecuta fuera de Docker con la configuración por defecto | Definir `SPRING_DATASOURCE_URL` y `SPRING_DATA_REDIS_HOST`, como en la [guía local](RUN_AUTH_SERVICE_LOCALLY.md) |
| `Connection refused` en el 5432 o el 6379 | Los contenedores no publican puertos | Crear `docker-compose.override.yml` |
| `Schema-validation: missing table` o `missing column` | `init.sql` cambió después de crear la base | Ver [cambios en `init.sql`](../../infra/README.md#cambios-en-initsql) |
| `ERROR loading RSA key` | Las claves están en otro formato | Convertirlas con los comandos del [README](../../README.md) |
| `Could not resolve placeholder 'JWT_PRIVATE_KEY'` | `.env` no se cargó en esa terminal | `set -a; source .env; set +a` |

## Al llamar a la API

| Síntoma | Causa |
|---|---|
| 401 en `/refresh` con un refresh token válido | La petición lleva también un access token expirado. Quita la cabecera `Authorization` |
| 401 en una ruta que no existe, incluso con un token válido | Spring redirige el error a `/error`, que también exige autenticación. Revisa la URL |
| 401 en `/mfa/verify` recién configurado TOTP | Falta confirmar con `/totp/verify-setup`, o pasaron los 5 minutos de la sesión MFA |
| 401 con un código TOTP que parece correcto | El reloj del móvil o del servidor está desajustado |
| 503 `Service unavailable` | Redis no responde y no se puede consultar la blacklist |

## Con el gateway

| Síntoma | Causa |
|---|---|
| 404 en `/actuator/health` | En el gateway la ruta es `/health` |
| 500 en `/api/auth/**` | No encuentra el host `auth-service`. Fuera de Docker, llama a auth-service directamente en el 8081 |

## Con Docker Compose

`docker compose up` falla al construir, porque solo api-gateway tiene `Dockerfile`. Levanta únicamente la infraestructura, como indica [CONTRIBUTING](../../CONTRIBUTING.md#3-getting-started).
