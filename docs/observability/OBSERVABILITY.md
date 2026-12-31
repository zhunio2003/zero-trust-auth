# Observabilidad

**Estado:** Prometheus y Grafana están en Docker Compose, pero ningún servicio publica métricas todavía.

## Lo que hay

- Prometheus intenta leer cuatro servicios cada 15 segundos, según [`prometheus.yml`](../../infra/prometheus/prometheus.yml).
- Grafana arranca sin fuentes de datos ni dashboards.
- Cada servicio Java incluye Actuator, y ml-policy-engine tiene `/health`.

| Servicio | Salud | Métricas que espera Prometheus |
|---|---|---|
| api-gateway | `:8080/health` | No está configurado |
| auth-service | `:8081/actuator/health` | `/actuator/prometheus` |
| authz-service | `:8082/actuator/health` | `/actuator/prometheus` |
| audit-log-service | `:8083/actuator/health` | `/actuator/prometheus` |
| ml-policy-engine | `:8000/health` | `/metrics` |

## Lo que falta

1. Añadir `micrometer-registry-prometheus` a los servicios Java y exponer el endpoint `prometheus` de Actuator.
2. Decidir cómo accede Prometheus a auth-service. Su configuración de seguridad solo deja pública `/actuator/health`, así que las métricas responderían 401.
3. Publicar `/metrics` en ml-policy-engine.
4. Añadir api-gateway a `prometheus.yml` y a la red `monitoring`.
5. Crear en `infra/grafana/provisioning/` la fuente de datos y los dashboards.
6. Instrumentar los servicios con OpenTelemetry, previsto en la [arquitectura](../architecture/DETAILED_ARCHITECTURE.md).

## Acceso

La red `monitoring` es interna y ni Prometheus ni Grafana publican puertos, así que no se abren desde el navegador. Para ver el estado de los servicios que lee Prometheus:

```bash
docker exec prometheus wget -qO- http://localhost:9090/api/v1/targets
```
