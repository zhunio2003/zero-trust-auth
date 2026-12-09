# Diagrama de Componentes — ZeroTrust Auth Platform

**Versión:** 1.1  
**Fecha:** 2026-12-08  
**Autor:** Miguel Angel Zhunio Remache  

---

## Diagrama

![Diagrama de componentes](../images/COMPONENT_DIAGRAM.svg)

<details>
<summary>Fuente Mermaid</summary>

```mermaid
---
title: Diagrama de componentes — ZeroTrust Auth Platform
---
graph TB
    %% ── Clientes externos ──
    Client["Cliente / Admin Dashboard"]

    %% ── Infraestructura de entrada ──
    Gateway["API Gateway<br/>Spring Cloud Gateway"]

    Client -->|HTTPS| Gateway

    %% ══════════════════════════════════════════
    %% AUTHENTICATION SERVICE
    %% ══════════════════════════════════════════
    subgraph AuthN["Authentication Service — Java + Spring Boot · :8081"]
        AuthN_RL["Rate Limiting<br/><i>Token Bucket (Sprint 3)</i>"]
        AuthN_CA["Credential Authentication<br/>Registro · Login (BCrypt)"]
        AuthN_MFA["MFA<br/>TOTP · WebAuthn"]
        AuthN_TM["Token Management<br/>JWT RS256 · Refresh rotation · Blacklist"]
        AuthN_JF["JWT Filter<br/>Valida firma + blacklist por request"]
        AuthN_EP["Event Publisher<br/><i>mock → Kafka (Sprint 3)</i>"]

        AuthN_RL -->|"request permitido"| AuthN_CA
        AuthN_CA -->|"mfaSessionToken"| AuthN_MFA
        AuthN_MFA -->|"segundo factor OK"| AuthN_TM
        AuthN_JF -->|"consulta jti"| AuthN_TM
        AuthN_RL -.->|evento| AuthN_EP
        AuthN_CA -.->|evento| AuthN_EP
        AuthN_MFA -.->|evento| AuthN_EP
        AuthN_TM -.->|evento| AuthN_EP
    end

    %% ══════════════════════════════════════════
    %% AUTHORIZATION SERVICE
    %% ══════════════════════════════════════════
    subgraph AuthZ["Authorization Service — Java + Spring Boot · :8082"]
        AuthZ_AE["Access Evaluator<br/>Claims del JWT + políticas ABAC"]
        AuthZ_EP["Event Publisher"]

        AuthZ_AE -.->|evento| AuthZ_EP
    end

    %% ══════════════════════════════════════════
    %% ML / POLICY ENGINE
    %% ══════════════════════════════════════════
    subgraph MLService["ML / Anomaly Detection + Policy Engine — Python + FastAPI · :8000"]
        ML_AD["Anomaly Detection<br/>Score de confianza"]
        ML_PE["Policy Engine<br/>Evaluación ABAC · deny by default"]
        ML_EP["Event Publisher"]

        ML_AD -->|"score (in-process)"| ML_PE
        ML_PE -.->|evento| ML_EP
        ML_AD -.->|evento| ML_EP
    end

    %% ══════════════════════════════════════════
    %% AUDIT LOG SERVICE
    %% ══════════════════════════════════════════
    subgraph AuditLog["Audit Log Service — Java + Spring Boot · :8083"]
        AL_EI["Event Ingestion<br/>Hash chaining"]
        AL_LQ["Log Query & Integrity<br/>Filtros · Verificación de cadena"]
        AL_EP["Event Publisher"]

        AL_EI -.->|evento| AL_EP
    end

    %% ══════════════════════════════════════════
    %% INFRAESTRUCTURA DE SOPORTE
    %% ══════════════════════════════════════════
    Kafka{{"Apache Kafka"}}
    Redis[("Redis")]
    PG_AuthN[("PostgreSQL — AuthN")]
    PG_AuthZ[("PostgreSQL — AuthZ")]
    Mongo_ML[("MongoDB — ML")]
    Mongo_Audit[("MongoDB — Audit")]
    Obs["Prometheus + Grafana + OpenTelemetry"]

    %% ── Flujo síncrono (REST) ──
    Gateway -->|"/api/auth/**"| AuthN_RL
    Gateway -->|"/api/authz/**"| AuthZ_AE
    Gateway -->|"/api/audit/**"| AL_LQ
    AuthZ_AE -->|"REST síncrono"| ML_PE

    %% ── Dependencias de datos: Authentication Service ──
    AuthN_RL --- Redis
    AuthN_CA --- PG_AuthN
    AuthN_MFA --- PG_AuthN
    AuthN_MFA ---|"mfa:* · webauthn:challenge:*"| Redis
    AuthN_TM --- Redis

    %% ── Dependencias de datos: Authorization Service ──
    AuthZ_AE --- PG_AuthZ

    %% ── Dependencias de datos: ML / Policy Engine ──
    ML_AD --- Mongo_ML

    %% ── Dependencias de datos: Audit Log Service ──
    AL_EI --- Mongo_Audit
    AL_LQ --- Mongo_Audit

    %% ── Mensajería asíncrona ──
    AuthN_EP -.->|publica| Kafka
    AuthZ_EP -.->|publica| Kafka
    ML_EP -.->|publica| Kafka
    AL_EP -.->|publica| Kafka
    Kafka -.->|consume| ML_AD
    Kafka -.->|consume| AL_EI

    %% ── Observabilidad ──
    AuthN -.->|métricas| Obs
    AuthZ -.->|métricas| Obs
    MLService -.->|métricas| Obs
    AuditLog -.->|métricas| Obs

    %% ── Estilos ──
    classDef client fill:#f1f5f9,stroke:#64748b,color:#0f172a
    classDef gateway fill:#fef3c7,stroke:#d97706,color:#78350f
    classDef java fill:#dbeafe,stroke:#2563eb,color:#1e3a8a
    classDef python fill:#dcfce7,stroke:#16a34a,color:#14532d
    classDef pending fill:#f8fafc,stroke:#94a3b8,color:#475569,stroke-dasharray:4 3
    classDef broker fill:#ede9fe,stroke:#7c3aed,color:#4c1d95
    classDef db fill:#e2e8f0,stroke:#475569,color:#0f172a
    classDef obs fill:#ffedd5,stroke:#ea580c,color:#7c2d12

    class Client client
    class Gateway gateway
    class AuthN_CA,AuthN_MFA,AuthN_TM,AuthN_JF,AuthZ_AE,AuthZ_EP,AL_EI,AL_LQ,AL_EP java
    class ML_AD,ML_PE,ML_EP python
    class AuthN_RL,AuthN_EP pending
    class Kafka broker
    class Redis,PG_AuthN,PG_AuthZ,Mongo_ML,Mongo_Audit db
    class Obs obs
```

</details>

---

## Leyenda

| Línea | Significado |
|---|---|
| `──▶` Sólida con flecha | Comunicación sincrónica (HTTP/REST) |
| `──` Sólida sin flecha | Dependencia de datos (base de datos) |
| `- -▶` Punteada con flecha | Comunicación asíncrona (eventos Kafka) o métricas |
| Caja con borde punteado | Componente planificado, todavía no implementado (Rate Limiting y Event Publisher real llegan en Sprint 3) |
| Color azul / verde | Servicio Java (Spring Boot) / servicio Python (FastAPI) |

---

## Componentes por servicio

### Authentication Service

| Componente | Responsabilidad | Dependencias externas |
|---|---|---|
| **Rate Limiting** | Algoritmo Token Bucket con contadores distribuidos. Primer filtro de todo request. *(Sprint 3)* | Redis |
| **Credential Authentication** | Registro y verificación de credenciales contra base de datos. | PostgreSQL |
| **MFA (TOTP / WebAuthn)** | Verificación de segundo factor — códigos temporales o autenticación de dispositivo. La sesión MFA (`mfa:<token>`, 5 min) y los challenges WebAuthn viven en Redis. | PostgreSQL (secretos TOTP, claves públicas WebAuthn), Redis |
| **Token Management** | Emisión de JWT (RS256, claims `sub`, `role`, `department`, `jti`), Refresh Tokens con rotación por familia y detección de reuso, blacklist de `jti` revocados. | Redis |
| **JWT Filter** | `OncePerRequestFilter` que valida firma y expiración del JWT y rechaza `jti` en blacklist (401; 503 si Redis no responde). | Redis |
| **Event Publisher** | Publica eventos de autenticación a Kafka para consumo asíncrono. Hoy es un `MockEventPublisher`; la versión Kafka llega en Sprint 3. | Kafka |

### Authorization Service

| Componente | Responsabilidad | Dependencias externas |
|---|---|---|
| **Access Evaluator** | Extrae atributos del JWT, consulta políticas ABAC y delega evaluación al Policy Engine vía HTTP. | PostgreSQL, ML/Policy Engine (HTTP) |
| **Event Publisher** | Publica decisiones de acceso a Kafka. | Kafka |

### ML / Anomaly Detection + Policy Engine

| Componente | Responsabilidad | Dependencias externas |
|---|---|---|
| **Anomaly Detection** | Consume eventos de Kafka para entrenamiento. Calcula score de confianza por request. | MongoDB, Kafka |
| **Policy Engine** | Evalúa políticas ABAC consumiendo score del ML en el mismo proceso. | Ninguna (recibe datos por parámetro) |
| **Event Publisher** | Publica resultados de evaluación a Kafka. | Kafka |

### Audit Log Service

| Componente | Responsabilidad | Dependencias externas |
|---|---|---|
| **Event Ingestion** | Consume eventos de Kafka y los persiste con hash chaining inmutable. | Kafka, MongoDB |
| **Log Query & Integrity** | Expone endpoints de consulta (`/api/audit/**` vía gateway) con filtros y verificación de integridad de la cadena. | MongoDB |
| **Event Publisher** | Publica eventos propios del servicio a Kafka. | Kafka |

---

## Trazabilidad con Threat Model

| Amenaza | Componente(s) que mitigan |
|---|---|
| E-01: JWT Manipulation | Token Management (RS256 + validación estricta) |
| E-02: ABAC Policy Misconfiguration | Access Evaluator + Policy Engine (policy testing, deny by default) |
| E-03: Token Reuse After Revocation | Token Management (revocación inmediata Redis + TTL) |
| S-01: Credential Stuffing | Rate Limiting + MFA + Anomaly Detection |
| S-02: Phishing de tokens | MFA — WebAuthn vinculado al dominio |
| T-01: Audit Log Tampering | Event Ingestion (hash chaining) + Log Query & Integrity (verificación) |
| R-01: Negación de acciones administrativas | Event Ingestion (registro inmutable por evento) |
| I-01: Exposición de datos en errores | Todos los servicios (manejo centralizado de errores) |
| D-01: Authentication Endpoint Flooding | Rate Limiting (Token Bucket) + Anomaly Detection |

---

## Referencias

- [UML Component Diagram — IBM](https://developer.ibm.com/articles/the-component-diagram/)
- [C4 Model — Component Diagram](https://c4model.com/#ComponentDiagram)
- [STRIDE Threat Model — Microsoft](https://learn.microsoft.com/en-us/azure/security/develop/threat-modeling-tool-threats)
