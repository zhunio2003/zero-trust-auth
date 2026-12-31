# Access token

Cómo es el JWT que emite auth-service y cómo se valida. Los motivos están en el [ADR-001](../adr/ADR-001-jwt-rs256.md) y el [ADR-003](../adr/ADR-003-access-token-blacklist.md).

## Contenido

| Claim | Contenido |
|---|---|
| `sub` | UUID del usuario |
| `role` | Rol |
| `department` | Departamento |
| `iat` | Cuándo se emitió |
| `exp` | Cuándo expira, 15 minutos después por defecto |
| `jti` | UUID del token. Es lo que se guarda en la blacklist |

El contenido va firmado, no cifrado: cualquiera que tenga el token puede leerlo. No añadas datos sensibles.

## Validación

`JwtAuthenticationFilter` revisa cada petición que trae `Authorization: Bearer <token>`:

1. La firma es válida y el algoritmo es RS256. Cualquier otro, incluido `none`, se rechaza.
2. El token no ha expirado.
3. Están los seis claims y ninguno está vacío.
4. El `jti` no está en la blacklist de Redis.

Si todo se cumple, el usuario queda autenticado con la autoridad `ROLE_<role>`.

## Respuestas de error

| Caso | Código | Cuerpo |
|---|---|---|
| El token no pasa la validación | 401 | `Invalid token` |
| La ruta exige autenticación y no hay token | 401 | Vacío |
| Redis no responde | 503 | `Service unavailable` |

El mensaje no dice qué comprobación falló. El motivo solo aparece en el log, en nivel `DEBUG`.

## Para quien escribe un cliente

**No envíes el access token al llamar a `/refresh`.** El filtro también actúa en las rutas públicas: si la cabecera lleva un token expirado, responde 401 antes de mirar el refresh token. Ojo con los clientes HTTP que añaden la cabecera a todas las peticiones.
