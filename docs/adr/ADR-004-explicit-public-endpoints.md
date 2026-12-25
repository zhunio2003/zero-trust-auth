# ADR-004: Declarar uno por uno los endpoints públicos

**Estado:** Aceptado
**Implementado en:** [SecurityConfig](../../services/auth-service/src/main/java/com/mazr/zerotrust/authservice/config/SecurityConfig.java)

## Contexto

El auth-service tenía `/api/auth/**` como público. Con ese comodín, cualquier endpoint nuevo bajo esa ruta nacía sin protección, incluido el futuro `/logout`, que sí necesita un usuario autenticado.

## Decisión

Los endpoints públicos se listan de forma explícita en `SecurityConfig`. Todo lo demás cae en `anyRequest().authenticated()`.

## Alternativas consideradas

- **Mantener el comodín y proteger las excepciones:** olvidar una excepción deja un endpoint abierto sin que nada falle.

## Consecuencias

- Un endpoint nuevo está protegido por defecto. Si alguien olvida declararlo público, responde 401 y el error se ve enseguida.
- Cada endpoint público nuevo exige tocar `SecurityConfig`, lo que lo hace visible en la revisión.
- `/api/auth/totp/**` y `/api/auth/webauthn/**` siguen siendo comodines y conviene reemplazarlos por rutas concretas.
