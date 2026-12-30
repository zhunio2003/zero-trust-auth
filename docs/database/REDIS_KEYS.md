# Claves en Redis

auth-service guarda en Redis todo lo que debe caducar solo. Cada clave tiene un TTL.

| Clave | Valor | TTL | Para qué sirve |
|---|---|---|---|
| `mfa:<mfaSessionToken>` | `userId` | 5 min | Recordar quién pasó la contraseña y aún debe el segundo factor |
| `webauthn:challenge:<userId>` | challenge | 5 min | Comprobar que el dispositivo firma el reto recién emitido |
| `refresh:<token>` | `userId:familyId` | 7 días | Saber de quién es un refresh token |
| `refresh:used:<token>` | `1` | 7 días | Marcar un refresh token ya usado |
| `family:revoked:<familyId>` | `1` | 7 días | Rechazar toda la familia tras un reuso |
| `blacklist:<jti>` | `revoked` | Lo que le quede al token | Rechazar un access token antes de que expire |

## Detalles que conviene conocer

- **Los refresh tokens usados no se borran.** Si se borrara `refresh:<token>`, un reuso parecería un token desconocido y no se podría revocar su familia.
- **`refresh:used` se escribe con `SETNX`.** Si llegan dos peticiones con el mismo token a la vez, solo una gana. La otra cuenta como reuso.
- **Cada rotación empieza otros 7 días.** El token nuevo tiene su propio TTL.
- **Solo hay un challenge por usuario.** Pedir otro reemplaza al anterior.
- **Todavía nadie escribe en `blacklist`.** El filtro JWT ya la consulta, pero la escritura llegará con el logout (US-02.6).

## Si Redis se cae

Las peticiones con access token reciben `503`, porque no se puede saber si está revocado. El motivo está en el [ADR-003](../adr/ADR-003-access-token-blacklist.md).

En Docker Compose, Redis guarda los datos en el volumen `redis_data` con `appendonly`, así que las sesiones sobreviven a un reinicio.

## Consultarlas en desarrollo

```bash
docker exec -it redis redis-cli
```

Dentro, entra con `AUTH <contraseña>` y luego:

```text
SCAN 0 MATCH mfa:* COUNT 100
TTL <clave>
```

Los valores de `mfa:` y `refresh:` dan acceso a sesiones: no los pegues en issues ni en logs.
