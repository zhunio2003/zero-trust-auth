# Ejecutar auth-service en tu máquina

Arranca auth-service con Gradle y deja en Docker solo PostgreSQL y Redis. Es la forma de probar los endpoints mientras el servicio no tenga `Dockerfile`.

## 1. Preparar

Necesitas `.env` con las claves RSA, como explica el [README](../../README.md). Después, abre los puertos de PostgreSQL y Redis en `127.0.0.1`:

```bash
cp docker-compose.override.example.yml docker-compose.override.yml
```

```bash
docker compose up -d postgres-authn redis
```

## 2. Arrancar

`application.yml` apunta a los nombres de los contenedores, que no existen fuera de Docker. Por eso hay que indicar `localhost`:

```bash
set -a; source .env; set +a
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/$POSTGRES_AUTHN_DB"
export SPRING_DATA_REDIS_HOST=localhost
./gradlew :services:auth-service:bootRun
```

En otra terminal, comprueba que responde `"status":"UP"`:

```bash
curl http://localhost:8081/actuator/health
```

## 3. Probar el flujo

Puedes usar Swagger en `http://localhost:8081/swagger-ui.html`, en este orden:

1. `/register` con una contraseña de 12 caracteres o más, con mayúscula, minúscula y número.
2. `/login`, que devuelve el `mfaSessionToken`. Dura 5 minutos.
3. `/totp/setup`. Escanea el código QR o copia el `secret` en tu app de autenticación.
4. `/totp/verify-setup` con el código de 6 dígitos.
5. `/mfa/verify` con un código vigente. Devuelve los dos tokens.
6. `/refresh` con el refresh token. Si lo repites con el mismo, responde 401: es la detección de reuso.

Cada campo está descrito en la [API de auth-service](../api/AUTH_SERVICE_API.md).

## 4. Parar

Detén el servicio con `Ctrl+C` y los contenedores con:

```bash
docker compose stop postgres-authn redis
```

Los datos se conservan. Si algo falla, mira la [guía de problemas frecuentes](TROUBLESHOOTING.md).
