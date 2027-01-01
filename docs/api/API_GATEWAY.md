# API Gateway

Única puerta de entrada al sistema, en el puerto 8080. Las rutas están en [`application.yml`](../../services/api-gateway/src/main/resources/application.yml).

## Rutas

| Ruta | Destino | ¿Responde hoy? |
|---|---|---|
| `/api/auth/**` | `auth-service:8081` | El servicio sí, cuando tenga contenedor |
| `/api/authz/**` | `authz-service:8082` | No, aún no tiene endpoints |
| `/api/audit/**` | `audit-log-service:8083` | No, aún no tiene endpoints |
| `/health` | El propio gateway | Sí |

La ruta llega al servicio sin cambios: `/api/auth/login` se recibe como `/api/auth/login`.

## Comportamiento actual

- Una ruta que no está en la tabla responde 404.
- Si el servicio de destino no se encuentra, responde 500. Lo correcto sería 502 o 503.
- El gateway no valida los tokens. Cada servicio debe hacerlo.
- Los destinos están escritos en `application.yml`. Docker Compose define `AUTH_SERVICE_URL`, `AUTHZ_SERVICE_URL` y `AUDIT_SERVICE_URL`, pero todavía nadie las lee.

## Pendiente

1. Leer los destinos desde las variables de entorno, para poder usarlo también fuera de Docker.
2. Devolver un error claro cuando un servicio no está disponible.
3. Configurar CORS y las cabeceras de seguridad.
4. Pasar la IP real del cliente a los servicios, que la necesitan para sus eventos.
