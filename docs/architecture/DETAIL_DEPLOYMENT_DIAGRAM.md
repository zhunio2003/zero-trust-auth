# Diagrama de Despliegue — ZeroTrust Auth Platform

**Versión:** 1.1  
**Fecha:** 2026-12-08  
**Autor:** Miguel Angel Zhunio Remache  

---

## Diagrama

![Diagrama de despliegue](../images/DEPLOYMENT_DIAGRAM.svg)

<details>
<summary>Fuente Mermaid</summary>

```mermaid
---
title: Diagrama de despliegue (Docker Compose) — ZeroTrust Auth Platform
---
graph TB

    %% ── Cliente externo ──
    Client["Cliente / Admin Dashboard"]

    subgraph Host["Host Docker — docker compose up"]

        %% ══════════════════════════════════════════
        %% RED: PUBLIC (bridge)
        %% ══════════════════════════════════════════
        subgraph Public["red: public · bridge"]
            Frontend["frontend<br/>nginx:alpine<br/>host :80 → 80"]
            Gateway["api-gateway<br/>Spring Cloud Gateway<br/>host :8080 → 8080"]
        end

        %% ══════════════════════════════════════════
        %% RED: SERVICES (bridge)
        %% ══════════════════════════════════════════
        subgraph Services["red: services · bridge"]
            AuthN["auth-service<br/>Spring Boot · :8081"]
            AuthZ["authz-service<br/>Spring Boot · :8082"]
            ML["ml-policy-engine<br/>FastAPI · :8000"]
            Audit["audit-log-service<br/>Spring Boot · :8083"]
            Kafka{{"kafka<br/>apache/kafka:3.9.0 · :9092<br/>vol: kafka_data"}}
        end

        %% ══════════════════════════════════════════
        %% RED: DATA (internal)
        %% ══════════════════════════════════════════
        subgraph Data["red: data · internal (sin salida a Internet)"]
            PG_AuthN[("postgres-authn<br/>postgres:17 · :5432<br/>vol: postgres_authn_data")]
            Redis[("redis<br/>redis:8 · :6379<br/>vol: redis_data")]
            PG_AuthZ[("postgres-authz<br/>postgres:17 · :5432<br/>vol: postgres_authz_data")]
            Mongo_ML[("mongodb-ml<br/>mongo:8 · :27017<br/>vol: mongodb_ml_data")]
            Mongo_Audit[("mongodb-auditlog<br/>mongo:8 · :27017<br/>vol: mongodb_auditlog_data")]
        end

        %% ══════════════════════════════════════════
        %% RED: MONITORING (internal)
        %% ══════════════════════════════════════════
        subgraph Monitoring["red: monitoring · internal"]
            Prometheus["prometheus<br/>prom/prometheus · :9090<br/>vol: prometheus_data"]
            Grafana["grafana<br/>grafana/grafana · :3000<br/>vol: grafana_data"]
        end
    end

    %% ── Entrada ──
    Client -->|"HTTP :80"| Frontend
    Client -->|"HTTP :8080"| Gateway

    %% ── Ruteo del gateway ──
    Gateway -->|"/api/auth/** → :8081"| AuthN
    Gateway -->|"/api/authz/** → :8082"| AuthZ
    Gateway -->|"/api/audit/** → :8083"| Audit
    AuthZ -->|"REST :8000"| ML

    %% ── Eventos ──
    AuthN -.->|publica| Kafka
    AuthZ -.->|publica| Kafka
    ML -.->|"publica / consume"| Kafka
    Kafka -.->|consume| Audit

    %% ── Datos ──
    AuthN --- PG_AuthN
    AuthN --- Redis
    AuthZ --- PG_AuthZ
    ML --- Mongo_ML
    Audit --- Mongo_Audit

    %% ── Métricas (scrape cada 15 s) ──
    Prometheus -.->|"/actuator/prometheus"| AuthN
    Prometheus -.->|"/actuator/prometheus"| AuthZ
    Prometheus -.->|"/metrics"| ML
    Prometheus -.->|"/actuator/prometheus"| Audit
    Grafana -->|datasource| Prometheus

    %% ── Estilos ──
    classDef client fill:#f1f5f9,stroke:#64748b,color:#0f172a
    classDef gateway fill:#fef3c7,stroke:#d97706,color:#78350f
    classDef java fill:#dbeafe,stroke:#2563eb,color:#1e3a8a
    classDef python fill:#dcfce7,stroke:#16a34a,color:#14532d
    classDef broker fill:#ede9fe,stroke:#7c3aed,color:#4c1d95
    classDef db fill:#e2e8f0,stroke:#475569,color:#0f172a
    classDef obs fill:#ffedd5,stroke:#ea580c,color:#7c2d12

    class Client client
    class Frontend,Gateway gateway
    class AuthN,AuthZ,Audit java
    class ML python
    class Kafka broker
    class PG_AuthN,PG_AuthZ,Mongo_ML,Mongo_Audit,Redis db
    class Prometheus,Grafana obs
```

</details>

---

## Leyenda

| Línea | Significado |
|---|---|
| `──▶` Sólida con flecha | Comunicación sincrónica (HTTP/REST) |
| `──` Sólida sin flecha | Dependencia de datos (lectura / escritura a base de datos) |
| `- -▶` Punteada con flecha | Comunicación asíncrona (eventos Kafka) o scrape de métricas (la flecha sale de Prometheus: es *pull*) |

---

## Contenedores

| Contenedor | Imagen | Puerto interno | Puerto host | Red(es) |
|---|---|---|---|---|
| frontend | nginx:alpine | 80 | 80 | public |
| api-gateway | Spring Cloud Gateway (build local) | 8080 | 8080 | public, services |
| auth-service | Spring Boot (build local) | 8081 | — | services, data, monitoring |
| authz-service | Spring Boot (build local) | 8082 | — | services, data, monitoring |
| ml-policy-engine | FastAPI (build local) | 8000 | — | services, data, monitoring |
| audit-log-service | Spring Boot (build local) | 8083 | — | services, data, monitoring |
| kafka | apache/kafka:3.9.0 | 9092 | — | services |
| postgres-authn | postgres:17 | 5432 | — | data |
| postgres-authz | postgres:17 | 5432 | — | data |
| mongodb-auditlog | mongo:8 | 27017 | — | data |
| mongodb-ml | mongo:8 | 27017 | — | data |
| redis | redis:8 | 6379 | — | data |
| prometheus | prom/prometheus:latest | 9090 | — | monitoring |
| grafana | grafana/grafana:latest | 3000 | — | monitoring |

> Solo `frontend` (:80) y `api-gateway` (:8080) exponen puertos al host. El resto opera exclusivamente en redes internas Docker.

---

## Redes Docker

| Red | Propósito | Contenedores |
|---|---|---|
| `public` | Tráfico externo — único punto de entrada al sistema | frontend, api-gateway |
| `services` | Comunicación entre microservicios y mensajería asíncrona | api-gateway, auth-service, authz-service, ml-policy-engine, audit-log-service, kafka |
| `data` | Acceso a bases de datos — `internal: true`, sin salida a Internet | auth-service, authz-service, ml-policy-engine, audit-log-service, postgres-authn, postgres-authz, mongodb-auditlog, mongodb-ml, redis |
| `monitoring` | Recolección y visualización de métricas operacionales — `internal: true` | auth-service, authz-service, ml-policy-engine, audit-log-service, prometheus, grafana |

> Los 4 microservicios pertenecen a las redes `services`, `data` y `monitoring` simultáneamente — necesitan comunicarse con Kafka, escribir en sus bases de datos y exponer métricas a Prometheus.  
> El `api-gateway` pertenece a `public` y `services` — es el único contenedor con acceso al exterior y a la red interna de servicios.

---

## Volúmenes Docker

| Volumen | Contenedor | Datos que persiste |
|---|---|---|
| `kafka_data` | kafka | Mensajes retenidos con offset — eventos no consumidos sobreviven reinicios |
| `postgres_authn_data` | postgres-authn | Usuarios, credenciales hasheadas, configuración MFA |
| `postgres_authz_data` | postgres-authz | Políticas ABAC |
| `mongodb_auditlog_data` | mongodb-auditlog | Eventos inmutables con hash chaining |
| `mongodb_ml_data` | mongodb-ml | Datos históricos de comportamiento y modelo ML entrenado |
| `redis_data` | redis | Refresh tokens activos, blacklist de tokens revocados, contadores de rate limiting |
| `prometheus_data` | prometheus | Métricas históricas de tiempo (latencia, contadores, estados) |
| `grafana_data` | grafana | Dashboards configurados y alertas |

> `frontend`, `api-gateway` y los 4 microservicios no tienen volumen — su estado vive en las bases de datos, no en el contenedor.

---

## Decisiones arquitectónicas

| Decisión | Justificación |
|---|---|
| Un solo puerto expuesto al host por tipo de tráfico | `frontend :80` para la UI, `api-gateway :8080` para la API. El resto opera en redes internas — ningún microservicio ni base de datos es accesible directamente desde el exterior. |
| Cuatro redes segmentadas | Aísla responsabilidades: `public` para entrada, `services` para lógica, `data` para almacenamiento, `monitoring` para observabilidad. Una brecha en un microservicio no da acceso directo a la red de datos. |
| Database per service con instancias separadas | PostgreSQL x2 y MongoDB x2 — cada servicio es dueño exclusivo de su instancia. Respeta el principio de database per service documentado en la Arquitectura Detallada. |
| Volumen en Kafka | Kafka retiene mensajes en disco. Sin volumen, los eventos no consumidos se pierden al reiniciar — crítico para el Audit Log Service que puede estar temporalmente caído. |
| OpenTelemetry sin contenedor propio | OpenTelemetry instrumenta el código de cada microservicio como librería. No es un proceso separado — exporta métricas directamente a Prometheus desde dentro de cada servicio. |

---

## Referencias

- [Docker Compose Networking](https://docs.docker.com/compose/networking/)
- [Docker Volumes](https://docs.docker.com/storage/volumes/)
- [Spring Boot Docker](https://spring.io/guides/topicals/spring-boot-docker/)
- [FastAPI Docker](https://fastapi.tiangolo.com/deployment/docker/)
- [Kafka Docker](https://kafka.apache.org/documentation/#docker)
