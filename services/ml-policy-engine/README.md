# ml-policy-engine

Detectará comportamientos anómalos y evaluará las políticas ABAC. Python 3.12 y FastAPI, en el puerto 8000.

**Estado:** solo existe `GET /health`. La detección de anomalías es la épica EP-04 del [backlog](../../docs/product/backlog/PRODUCT_BACKLOG_EPICAS_ZEROTRUST.md).

## Estructura

| Carpeta | Contenido previsto |
|---|---|
| `app/main.py` | Aplicación FastAPI y `/health` (ya existe) |
| `app/api/routes/` | Endpoints |
| `app/core/` | Configuración |
| `app/events/` | Consumo de eventos de Kafka |
| `app/models/` | Modelos de datos |
| `app/repositories/` | Acceso a MongoDB |
| `app/services/` | Cálculo del score y evaluación de políticas |
| `tests/` | Tests con Pytest |

## Desarrollo

Desde esta carpeta:

```bash
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

La documentación interactiva queda en `http://localhost:8000/docs`.

## Tests y estilo

```bash
pytest
flake8 .
```

Todavía no tiene `Dockerfile`, así que Docker Compose no puede construirlo.
