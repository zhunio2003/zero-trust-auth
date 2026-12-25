# ADR-003: Revocar access tokens con una blacklist en Redis

**Estado:** Aceptado
**Implementado en:** [TokenBlacklistService](../../services/auth-service/src/main/java/com/mazr/zerotrust/authservice/service/TokenBlacklistService.java), [JwtAuthenticationFilter](../../services/auth-service/src/main/java/com/mazr/zerotrust/authservice/security/JwtAuthenticationFilter.java)

## Contexto

Un JWT es válido hasta que expira, aunque el usuario cierre la sesión. La amenaza E-03 del [Threat Model](../security/THREAT-MODEL_STRIDE_ZEROTRUST.md) describe justo ese caso: reutilizar un token después de revocarlo.

## Decisión

Al revocar un access token se guarda su `jti` en Redis como `blacklist:<jti>`. El TTL es el tiempo que le queda al token, de modo que la entrada desaparece cuando ya no hace falta.

El filtro JWT consulta la blacklist en cada request con token. Si Redis no responde, contesta **503** y no deja pasar la petición (*fail closed*).

## Alternativas consideradas

- **Solo expiración corta:** no necesita estado, pero deja una ventana en la que un token revocado sigue funcionando.
- **Dejar pasar si Redis cae (*fail open*):** más disponible, pero bastaría con tumbar Redis para saltarse la revocación.
- **Guardar la blacklist en PostgreSQL:** no tiene TTL nativo y añade latencia de disco a cada request.

## Consecuencias

- La revocación es inmediata.
- Redis pasa a ser una dependencia crítica: sin él, ningún request con token es aceptado.
- Se guarda el `jti`, no el token, así que leer la blacklist no expone credenciales.
- Falta el endpoint `POST /api/auth/logout` (US-02.6), que será quien escriba en la blacklist.
