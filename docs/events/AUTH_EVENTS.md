# Eventos de autenticación

Eventos que publica `auth-service` para que los consuman el Audit Log Service y el motor de ML.

> Hoy el publicador es `MockEventPublisher`, que no envía nada. La publicación en Kafka llega con TS-02.8.

## Formato actual

| Campo | Contenido |
|---|---|
| `userId` | Usuario afectado, o `null` si no se pudo identificar |
| `ip` | IP de origen del request |
| `userAgent` | Cabecera `User-Agent` |
| `timestamp` | Momento en que se creó el evento |
| `result` | Qué pasó, según la tabla siguiente |

## Eventos existentes

| `result` | Cuándo se publica | `userId` |
|---|---|---|
| `REFRESH_SUCCESS` | Se entregó un par de tokens nuevo | Sí |
| `REFRESH_FAILED` | El refresh token no existe, expiró, está mal formado o su familia está revocada | `null` |
| `TOKEN_REUSE_DETECTED` | Se presentó un refresh token ya usado y se revocó su familia | `null` |

## Regla

Un evento **nunca** lleva tokens, contraseñas ni códigos TOTP. Los eventos se guardan y los leen otros servicios, así que una credencial ahí sería una fuga.

## Pendiente

- Registro, login, MFA y logout todavía no publican eventos.
- TS-02.8 pide un campo `event_type`, que aún no existe.
- `ip` es la dirección de quien se conecta a auth-service. Detrás del gateway será la IP del gateway, no la del cliente.
- `TOKEN_REUSE_DETECTED` no indica qué usuario ni qué familia se vieron afectados.
