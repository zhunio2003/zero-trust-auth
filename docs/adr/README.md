# Architecture Decision Records — ZeroTrust Auth Platform

Un ADR registra una decisión técnica relevante: qué problema había, qué se decidió y qué consecuencias tiene.
La [Definition of Done](../product/DEFINITION_OF_DONE_ZEROTRUST.md) pide uno por cada historia que introduzca una decisión de este tipo.

## Reglas

- Un archivo por decisión: `ADR-NNN-titulo-corto.md`, con numeración correlativa.
- Un ADR aceptado no se reescribe. Si la decisión cambia, se crea otro y el anterior pasa a **Reemplazado por ADR-NNN**.
- Estados posibles: **Propuesto**, **Aceptado**, **Reemplazado**.

## Plantilla

```markdown
# ADR-NNN: Título

**Estado:** Propuesto | Aceptado | Reemplazado por ADR-NNN
**Implementado en:** clases o archivos

## Contexto
## Decisión
## Alternativas consideradas
## Consecuencias
```

## Índice

| ADR | Decisión | Estado |
|---|---|---|
| [ADR-001](ADR-001-jwt-rs256.md) | Firmar los access tokens con RS256 | Aceptado |
| [ADR-002](ADR-002-refresh-token-rotation.md) | Rotar los refresh tokens y detectar su reutilización | Aceptado |
| [ADR-003](ADR-003-access-token-blacklist.md) | Revocar access tokens con una blacklist en Redis | Aceptado |
| [ADR-004](ADR-004-explicit-public-endpoints.md) | Declarar uno por uno los endpoints públicos | Aceptado |
