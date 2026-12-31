# authz-service

Decidirá si un usuario autenticado puede acceder a un recurso, según políticas ABAC. Java 21 y Spring Boot.

**Estado:** solo existe la aplicación base, sin endpoints ni entidades.

## Qué hará

| Historia | Contenido |
|---|---|
| TS-03.1 | Leer `sub`, `role` y `department` del JWT, sin consultar la base de auth-service |
| TS-03.2 | Guardar las políticas en su propio PostgreSQL. Si ninguna cubre el recurso, se deniega |
| TS-03.3 | Pedir la decisión a ml-policy-engine. Si no responde, se deniega |
| TS-03.4 | Publicar cada decisión en Kafka |

Los criterios completos están en el [backlog](../../docs/product/backlog/PRODUCT_BACKLOG_ZEROTRUST.md).

## Antes de empezar

- **Puerto:** falta `server.port: 8082`. Sin él arranca en el 8080, que es el del gateway.
- **Kafka:** Docker Compose le pasa `KAFKA_BOOTSTRAP_SERVERS`, pero Spring no la lee sola. Hay que enlazarla con `spring.kafka.bootstrap-servers`.
- **Esquema:** `infra/db/postgres-authz/` está vacía y Docker Compose aún no monta ningún `init.sql` para esta base.
- **Imagen:** no tiene `Dockerfile`.

## Tests

Desde la raíz del repositorio:

```bash
./gradlew :services:authz-service:test
```

Hoy solo comprueban que el contexto de Spring arranca, con H2 en memoria.

## Más información

- [Contenido del access token](../../docs/security/ACCESS_TOKEN.md)
- [Arquitectura detallada](../../docs/architecture/DETAILED_ARCHITECTURE.md)
