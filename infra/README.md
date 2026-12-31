# Infraestructura

Configuración de los contenedores que define [`docker-compose.yml`](../docker-compose.yml).

| Carpeta | Contenido | Estado |
|---|---|---|
| `db/postgres-authn/` | Esquema de usuarios, TOTP y WebAuthn | En uso |
| `db/postgres-authz/` | Esquema de políticas ABAC | Vacía |
| `db/mongodb-audit/` | Colecciones de auditoría | Vacía |
| `db/mongodb-ml/` | Colecciones de comportamiento | Vacía |
| `prometheus/` | Servicios de los que se leerán métricas, cada 15 segundos | Configurada; los servicios [aún no las publican](../docs/observability/OBSERVABILITY.md) |
| `grafana/provisioning/` | Fuentes de datos y dashboards | Vacía |
| `kafka/` | Configuración de Kafka, que hoy vive en `docker-compose.yml` | Vacía |

## Cambios en `init.sql`

PostgreSQL ejecuta `init.sql` solo la primera vez, cuando el volumen está vacío. Si lo cambias después, la base existente no se entera y auth-service puede fallar al arrancar, porque Hibernate valida el esquema.

En desarrollo hay que recrear el volumen `postgres_authn_data`, lo que **borra todos los usuarios**. Si los datos importan, aplica el cambio con un `ALTER TABLE`.

## Acceso local a PostgreSQL y Redis

Las bases de datos no publican puertos. Para conectarte desde tu máquina, copia el archivo de ejemplo, que los abre solo en `127.0.0.1`:

```bash
cp docker-compose.override.example.yml docker-compose.override.yml
```
