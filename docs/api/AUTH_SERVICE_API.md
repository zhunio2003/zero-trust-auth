# API del Authentication Service

Referencia de los endpoints de `auth-service`. Ruta base: `/api/auth`. Todos reciben y devuelven JSON por `POST`, y hoy todos son públicos.

## Resumen

| Endpoint | Recibe | Devuelve |
|---|---|---|
| `/register` | `email`, `password`, `role`, `department` | 201 con `id`, `email`, `role`, `department`, `createdAt` |
| `/login` | `email`, `password` | `mfaSessionToken`, `mfaMethod` |
| `/totp/setup` | `mfaSessionToken` | `secret`, `qrCodeUrl` |
| `/totp/verify-setup` | `mfaSessionToken`, `totpCode` | `message` |
| `/mfa/verify` | `mfaSessionToken`, `totpCode` | `message`, `accessToken`, `refreshToken` |
| `/refresh` | `refreshToken` | `message`, `accessToken`, `refreshToken` |
| `/webauthn/register/init` | `mfaSessionToken` | `challenge`, `userId` |
| `/webauthn/register/complete` | `mfaSessionToken`, `credentialId`, `publicKey`, `signature`, `deviceName`, `signCount` | `message` |
| `/webauthn/authenticate/init` | `mfaSessionToken` | `challenge`, `userId` |
| `/webauthn/authenticate/complete` | `mfaSessionToken`, `credentialId`, `signature`, `signCount` | `message` (todavía no emite tokens) |

## Flujo con TOTP

1. `/register` crea el usuario.
2. `/login` comprueba la contraseña y abre una sesión MFA de 5 minutos. **No** devuelve tokens.
3. La primera vez, `/totp/setup` entrega el código QR y `/totp/verify-setup` confirma la configuración.
4. `/mfa/verify` comprueba el código y entrega el access token y el refresh token.
5. `/refresh` cambia el refresh token por un par nuevo. El anterior deja de servir.

Los requests protegidos llevan el access token en la cabecera `Authorization: Bearer <accessToken>`.

## Reglas de la contraseña

Mínimo 12 caracteres, con al menos una mayúscula, una minúscula y un número.

## Errores

| Código | Cuándo |
|---|---|
| 400 | Falta un campo o no cumple la validación |
| 401 | Credenciales, sesión MFA, código o token inválidos |
| 409 | El email ya está registrado |
| 503 | Redis no responde al consultar la blacklist de un access token |

`/refresh` responde el mismo 401 si el token no existe, expiró o ya se usó. Así el cliente no puede distinguir un caso de otro. Más detalle en el [ADR-002](../adr/ADR-002-refresh-token-rotation.md).

## Pendiente

- `POST /logout` (US-02.6).
- Emitir tokens al completar la autenticación con WebAuthn (US-02.2).
