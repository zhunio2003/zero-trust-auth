# ADR-001: Firmar los access tokens con RS256

**Estado:** Aceptado
**Implementado en:** [JwtService](../../services/auth-service/src/main/java/com/mazr/zerotrust/authservice/service/JwtService.java), [JwtValidator](../../services/auth-service/src/main/java/com/mazr/zerotrust/authservice/security/JwtValidator.java)

## Contexto

El auth-service emite los access tokens, pero otros servicios también necesitan verificarlos. El [Threat Model](../security/THREAT-MODEL_STRIDE_ZEROTRUST.md) exige rechazar tokens con algoritmo `none` o con firma inválida, sin excepciones.

## Decisión

Los access tokens se firman con RS256. El auth-service firma con la clave privada y cualquier verificador usa solo la clave pública. El validador acepta únicamente RS256: borra la lista de algoritmos por defecto de la librería y añade solo ese.

El validador también exige que existan `sub`, `iat`, `exp`, `jti`, `role` y `department`.

## Alternativas consideradas

- **HS256:** más simple y rápido, pero usa un único secreto compartido. Cualquier servicio capaz de verificar tokens también podría emitirlos.

## Consecuencias

- Comprometer un servicio que solo verifica no permite fabricar tokens.
- Las claves llegan por `JWT_PRIVATE_KEY` y `JWT_PUBLIC_KEY`, y nunca se guardan en el repositorio. Los tests usan un par propio que no protege nada real.
- Todavía no hay rotación de claves: los tokens no llevan `kid`, así que cambiar el par invalida todos los access tokens vigentes.
