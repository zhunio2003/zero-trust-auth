# Diagramas — ZeroTrust Auth Platform

Cada diagrama tiene su fuente Mermaid (`*.mermaid`, en esta carpeta) y su versión renderizada en [`docs/images/`](../images/).
Si cambias una fuente, vuelve a generar el SVG:

```bash
npx -p @mermaid-js/mermaid-cli mmdc -b white -i docs/diagrams/<NOMBRE>.mermaid -o docs/images/<NOMBRE>.svg
```

**Colores:** gris = cliente · ámbar = entrada (gateway / frontend) · azul = servicio Java · verde = servicio Python · morado = Kafka · pizarra = base de datos · naranja = observabilidad. Una caja con borde punteado indica un componente todavía no implementado.

## Arquitectura

| Diagrama | Qué responde | Fuente |
|---|---|---|
| [Arquitectura inicial](../images/INITIAL_ARCHITECTURE.svg) | ¿Qué piezas tiene el sistema y cómo se hablan? | [INITIAL_ARCHITECTURE.mermaid](INITIAL_ARCHITECTURE.mermaid) |
| [Componentes](../images/COMPONENT_DIAGRAM.svg) | ¿Qué hay dentro de cada microservicio? — detalle en [DETAIL_COMPONENT_DIAGRAM.md](../architecture/DETAIL_COMPONENT_DIAGRAM.md) | [COMPONENT_DIAGRAM.mermaid](COMPONENT_DIAGRAM.mermaid) |
| [Despliegue](../images/DEPLOYMENT_DIAGRAM.svg) | ¿Qué contenedores, redes, puertos y volúmenes levanta Docker Compose? — detalle en [DETAIL_DEPLOYMENT_DIAGRAM.md](../architecture/DETAIL_DEPLOYMENT_DIAGRAM.md) | [DEPLOYMENT_DIAGRAM.mermaid](DEPLOYMENT_DIAGRAM.mermaid) |
| [Flujo principal de un request](../images/SEQUENCE_MAIN_REQUEST_FLOW.svg) | ¿Cómo se decide si un request accede o no? | [SEQUENCE_MAIN_REQUEST_FLOW.mermaid](SEQUENCE_MAIN_REQUEST_FLOW.mermaid) |

## Authentication Service

| Diagrama | Qué responde | Fuente |
|---|---|---|
| [Modelo de datos (PostgreSQL)](../images/AUTHN_DATA_MODEL.svg) | ¿Qué tablas guarda auth-service? | [AUTHN_DATA_MODEL.mermaid](AUTHN_DATA_MODEL.mermaid) |
| [Claves en Redis](../images/AUTHN_REDIS_KEYS.svg) | ¿Qué se guarda en Redis, con qué TTL y quién lo usa? | [AUTHN_REDIS_KEYS.mermaid](AUTHN_REDIS_KEYS.mermaid) |
| [Registro, login y TOTP](../images/SEQUENCE_REGISTER_LOGIN_TOTP.svg) | ¿Cómo se registra un usuario y obtiene sus tokens? | [SEQUENCE_REGISTER_LOGIN_TOTP.mermaid](SEQUENCE_REGISTER_LOGIN_TOTP.mermaid) |
| [WebAuthn](../images/SEQUENCE_WEBAUTHN.svg) | ¿Cómo se registra y usa una llave / passkey? | [SEQUENCE_WEBAUTHN.mermaid](SEQUENCE_WEBAUTHN.mermaid) |
| [Request protegido](../images/SEQUENCE_PROTECTED_REQUEST.svg) | ¿Qué valida el filtro JWT en cada request? | [SEQUENCE_PROTECTED_REQUEST.mermaid](SEQUENCE_PROTECTED_REQUEST.mermaid) |
| [Refresh y revocación](../images/SEQUENCE_REFRESH_REVOKE.svg) | ¿Cómo funciona la rotación, la detección de reuso y el logout? | [SEQUENCE_REFRESH_REVOKE.mermaid](SEQUENCE_REFRESH_REVOKE.mermaid) |

## Pendientes que muestran los diagramas

- `POST /webauthn/authenticate/complete` verifica el dispositivo pero no emite `accessToken` ni `refreshToken` (sí lo hace `/mfa/verify` con TOTP).
- `POST /api/auth/refresh` ya está expuesto. La blacklist existe en el servicio, pero `AuthController` aún no expone `/logout` (US-02.6).
- Rate Limiting (TS-02.7) y la publicación real a Kafka (TS-02.8) están planificados para Sprint 3: hoy el publicador es un `MockEventPublisher`.
