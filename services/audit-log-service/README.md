# audit-log-service

Guardará los eventos de todos los servicios de forma que cualquier cambio posterior se detecte. Java 21 y Spring Boot.

**Estado:** solo existe la aplicación base, sin endpoints ni consumidores.

## Qué hará

| Historia | Contenido |
|---|---|
| TS-05.1 | Consumir de Kafka los eventos de los demás servicios |
| TS-05.2 | Guardarlos en MongoDB con hash chaining |
| TS-05.3 | Consultarlos con filtros |
| TS-05.4 | Verificar la cadena completa |
| TS-05.5 | Publicar sus propios eventos |

## Hash chaining

Cada evento guarda el hash del anterior, y su propio hash se calcula incluyendo ese valor. Si alguien modifica un evento antiguo, su hash deja de coincidir y la cadena se rompe desde ese punto.

El script [`verify-audit-chain.sh`](../../scripts/verify-audit-chain.sh) está reservado para esa comprobación, pero aún no hace nada.

## Antes de empezar

- **Puerto:** falta `server.port: 8083`. Sin él arranca en el 8080, que es el del gateway.
- **MongoDB y Kafka:** Docker Compose le pasa `MONGODB_URL` y `KAFKA_BOOTSTRAP_SERVERS`, pero Spring no las lee solas. Hay que enlazarlas en la configuración.
- **Eventos:** auth-service todavía usa un publicador simulado, así que no hay nada que consumir. El formato actual está en [eventos de autenticación](../../docs/events/AUTH_EVENTS.md).
- **Imagen:** no tiene `Dockerfile`.

## Tests

Desde la raíz del repositorio:

```bash
./gradlew :services:audit-log-service:test
```

Hoy solo comprueban que el contexto de Spring arranca.
