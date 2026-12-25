# ADR-002: Rotar los refresh tokens y detectar su reutilización

**Estado:** Aceptado
**Implementado en:** [RefreshTokenService](../../services/auth-service/src/main/java/com/mazr/zerotrust/authservice/service/RefreshTokenService.java), [SessionService](../../services/auth-service/src/main/java/com/mazr/zerotrust/authservice/service/SessionService.java)

## Contexto

Un refresh token vive 7 días. Si alguien lo roba y el token es reutilizable, puede renovar la sesión durante todo ese tiempo sin que nadie lo note.

## Decisión

Cada refresh token sirve una sola vez. Al usarlo se emite otro de la misma **familia**, es decir, la cadena de tokens que nace de un mismo login.

| Clave en Redis | Contenido | TTL |
|---|---|---|
| `refresh:<token>` | `userId:familyId` | 7 días |
| `refresh:used:<token>` | marca de uso, escrita con `SETNX` | 7 días |
| `family:revoked:<familyId>` | marca de familia revocada | 7 días |

Si un token ya usado vuelve a aparecer, se revoca la familia completa. No se puede saber si quien lo presenta es la víctima o el atacante, así que ambos deben volver a iniciar sesión.

La marca de uso se escribe con `SETNX` porque es atómico: si llegan dos peticiones a la vez con el mismo token, solo una gana.

## Alternativas consideradas

- **Refresh token fijo:** más simple, pero un robo pasa inadvertido.
- **Borrar el token al usarlo:** impide reutilizarlo, pero un token robado se vería igual que uno inexistente y no habría forma de detectar el ataque.

## Consecuencias

- El reuso se detecta y publica el evento `TOKEN_REUSE_DETECTED`. El cliente recibe un 401.
- Un cliente legítimo que envíe dos veces el mismo token, por ejemplo al reintentar, también pierde la sesión. No hay periodo de gracia.
- Revocar la familia no invalida los access tokens ya emitidos: siguen siendo válidos hasta que expiran (15 minutos por defecto).
- El TTL de 7 días está fijo en el código. La propiedad `jwt.refresh-token-expiry` existe, pero todavía no se usa.
