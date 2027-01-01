# Documentación — ZeroTrust Auth Platform

| Quiero… | Documento |
|---|---|
| Saber qué es el proyecto y para quién | [Product Vision](product/PRODUCT_VISION_ZEROTRUST.md) |
| Entender un término | [Glosario](GLOSSARY.md) |
| Entender cómo encajan los servicios | [Arquitectura detallada](architecture/DETAILED_ARCHITECTURE.md) |
| Trabajar en un servicio concreto | [auth-service](../services/auth-service/README.md) · [authz-service](../services/authz-service/README.md) · [audit-log-service](../services/audit-log-service/README.md) · [ml-policy-engine](../services/ml-policy-engine/README.md) |
| Ver los flujos en imágenes | [Diagramas](diagrams/README.md) |
| Saber por qué se decidió algo | [ADR](adr/README.md) |
| Llamar a la API de autenticación | [API de auth-service](api/AUTH_SERVICE_API.md) |
| Conocer las rutas del gateway | [API Gateway](api/API_GATEWAY.md) |
| Consumir los eventos | [Eventos de autenticación](events/AUTH_EVENTS.md) |
| Conocer las tablas de usuarios y MFA | [Base de datos de autenticación](database/AUTHN_DATABASE.md) |
| Saber qué se guarda en Redis | [Claves en Redis](database/REDIS_KEYS.md) |
| Configurar el entorno | [Variables de entorno](configuration/ENVIRONMENT_VARIABLES.md) |
| Ejecutar auth-service en mi máquina | [Guía local](guides/RUN_AUTH_SERVICE_LOCALLY.md) |
| Resolver un error conocido | [Problemas frecuentes](guides/TROUBLESHOOTING.md) |
| Ver el estado de las métricas | [Observabilidad](observability/OBSERVABILITY.md) |
| Conocer contenedores, redes y puertos | [Despliegue](architecture/DETAIL_DEPLOYMENT_DIAGRAM.md) e [infraestructura](../infra/README.md) |
| Revisar amenazas y su estado | [Threat Model](security/THREAT-MODEL_STRIDE_ZEROTRUST.md) |
| Saber qué lleva el access token y cómo se valida | [Access token](security/ACCESS_TOKEN.md) |
| Ver las tecnologías y sus versiones | [Stack](stack/TECHNOLOGY_STACK_ZEROTRUST.md) |
| Saber qué falta por hacer | [Product Backlog](product/backlog/PRODUCT_BACKLOG_ZEROTRUST.md) |
| Saber cuándo algo está terminado | [Definition of Done](product/DEFINITION_OF_DONE_ZEROTRUST.md) |
| Seguir los sprints | [Sprint 1](sprint/sprint-1/SPRINT_REVIEW_SPRINT1.md) · [Sprint 2](sprint/sprint-2/SPRINT_PLANNING_SPRINT2.md) ([estado](sprint/sprint-2/SPRINT_STATUS_SPRINT2.md)) |
| Contribuir | [CONTRIBUTING](../CONTRIBUTING.md) |
| Entender el pipeline de CI | [Pipeline de CI](ci/CI_PIPELINE.md) |
| Saber qué está probado y qué falta | [Tests de auth-service](testing/AUTH_SERVICE_TESTS.md) |
