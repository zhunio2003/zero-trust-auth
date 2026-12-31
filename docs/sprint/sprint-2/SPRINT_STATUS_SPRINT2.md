# Estado del Sprint 2

Situación al 30/12/2026, comparando el código con los criterios del [Sprint Planning](SPRINT_PLANNING_SPRINT2.md). No sustituye a la Sprint Review, que se hará al cerrar el sprint.

| Historia | SP | Estado | Qué falta |
|---|:---:|:---:|---|
| US-02.1 Registro | 3 | 🟡 | Que el mensaje del 409 sea genérico |
| US-02.2 Login con MFA | 8 | 🟡 | Tokens tras WebAuthn, eventos de login y elegir el método MFA del usuario |
| TS-02.3 Emisión de tokens | 5 | 🟡 | Que la duración del refresh token sea configurable |
| TS-02.4 Validación de tokens | 5 | 🟡 | Tests de la blacklist y del reuso |
| TS-02.5 Renovación | 3 | 🟡 | Test de reuso en `SessionServiceTest` |
| US-02.6 Cierre de sesión | 2 | ⚪ | El endpoint, su evento y sus tests. El servicio de blacklist ya existe |

🟡 En curso · ⚪ Sin empezar

## Diferencias con lo planificado

- **Contraseña:** el plan pide 8 caracteres como mínimo y el código exige 12. Conviene actualizar el criterio.
- **Refresh token desconocido:** el plan pide revocar su familia, pero sin el registro en Redis no se sabe cuál es. Se responde 401, y la familia solo se revoca cuando el token se reutiliza.
- **Refresh token usado:** el plan dice que se destruye. En realidad se marca como usado, porque borrarlo impediría detectar el reuso. Ver el [ADR-002](../../adr/ADR-002-refresh-token-rotation.md).

## Para cerrar el sprint

1. Completar los tests de reuso.
2. Terminar los pendientes de registro y login.
3. Implementar `POST /api/auth/logout`.
4. Crear el `Dockerfile` de auth-service, que exige la Definition of Done del sprint.
5. Hacer la Review y la Retrospective.
