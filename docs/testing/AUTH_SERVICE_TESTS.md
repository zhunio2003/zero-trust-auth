# Tests de auth-service

Qué comprueban hoy los tests y qué falta. Las normas para escribirlos están en [CONTRIBUTING](../../CONTRIBUTING.md#7-testing-requirements).

| Clase | Qué comprueba | Qué falta |
|---|---|---|
| `RegistrationServiceTest` | Registro correcto, email repetido y respuesta sin contraseña | — |
| `LoginServiceTest` | Login correcto, email inexistente y contraseña incorrecta | — |
| `TotpServiceTest` | Setup, código incorrecto al confirmar y sesión MFA caducada | Confirmación correcta y todo `verify`, que emite los tokens |
| `WebAuthnServiceTests` | Rechazo de una autenticación con datos inválidos | Registro, autenticación correcta y contador de firmas |
| `JwtServiceTest` | Claims del token | — |
| `JwtValidatorTest` | Token válido, expirado, mal formado, sin firma, con otra clave, con otro algoritmo o sin un claim | — |
| `RefreshTokenServiceTest` | Datos guardados, TTL y consumo de un token válido | Token desconocido, reuso, familia revocada y valor corrupto |
| `SessionServiceTest` | Refresh correcto y token inválido | Reuso, cuyo test está creado pero vacío, y usuario borrado |
| `AuthServiceApplicationTests` | Que el contexto de Spring arranca | — |

Aún no tienen tests `AuthController`, `GlobalExceptionHandler`, `JwtAuthenticationFilter`, `SecurityConfig` ni `TokenBlacklistService`.

## Por dónde seguir

1. Reuso en `SessionServiceTest` y `RefreshTokenServiceTest`: es la defensa contra el robo de refresh tokens.
2. `JwtAuthenticationFilter`: token en la blacklist (`401`) y Redis caído (`503`).
3. `TotpService.verify`: es el paso que entrega los tokens.

## Ejecutar solo una parte

```bash
./gradlew :services:auth-service:test --tests '*SessionServiceTest'
./gradlew :services:auth-service:test --tests '*SessionServiceTest.refreshSuccessReturnsNewTokens'
```

Un test vacío siempre pasa. Para saber si uno sirve, rompe a propósito la línea que protege y comprueba que falla.
