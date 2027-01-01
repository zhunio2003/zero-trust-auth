# Glosario

Los términos que más se repiten en el proyecto, en pocas palabras.

## Identidad y acceso

| Término | Significado |
|---|---|
| **Zero Trust** | Ninguna petición es de confianza por venir de dentro. Todas se verifican |
| **Autenticación (AuthN)** | Comprobar quién eres |
| **Autorización (AuthZ)** | Comprobar qué puedes hacer |
| **MFA** | Pedir una segunda prueba de identidad además de la contraseña |
| **TOTP** | Código de 6 dígitos que cambia cada 30 segundos |
| **WebAuthn / Passkey** | Segundo factor en el que el dispositivo firma un reto con una clave privada que nunca sale de él |
| **Challenge** | Valor de un solo uso que el dispositivo debe firmar |
| **ABAC** | Decidir el acceso según atributos, como rol, departamento u hora |

## Tokens

| Término | Significado |
|---|---|
| **JWT** | Token firmado con datos del usuario. Se puede leer, pero no modificar sin romper la firma |
| **Claim** | Cada dato dentro del JWT |
| **`jti`** | Identificador único de un JWT |
| **RS256** | Firma con dos claves: la privada firma y la pública verifica |
| **Access token** | Token de vida corta que acompaña cada petición |
| **Refresh token** | Token de un solo uso que sirve para pedir otro par |
| **Rotación** | Entregar un refresh token nuevo cada vez que se usa el anterior |
| **Familia** | Todos los refresh tokens que nacen del mismo login |
| **Reuso** | Presentar un refresh token ya usado. Puede indicar un robo, así que se revoca la familia |
| **Blacklist** | Lista de access tokens revocados antes de expirar |

## Diseño

| Término | Significado |
|---|---|
| **Fail closed** | Si una comprobación no se puede hacer, se deniega |
| **Hash chaining** | Cada registro incluye el hash del anterior, de modo que un cambio rompe la cadena |
| **Token Bucket** | Límite de peticiones: cada una gasta una ficha y las fichas se reponen con el tiempo |
| **TTL** | Tiempo que vive una clave antes de borrarse sola |
| **`SETNX`** | Escritura en Redis que solo funciona si la clave no existe |
| **ADR** | Documento que explica una decisión técnica y sus motivos |
| **STRIDE** | Método para clasificar amenazas en seis tipos |

Dónde se aplica cada uno: [arquitectura](architecture/DETAILED_ARCHITECTURE.md), [access token](security/ACCESS_TOKEN.md), [claves en Redis](database/REDIS_KEYS.md) y [ADR](adr/README.md).
