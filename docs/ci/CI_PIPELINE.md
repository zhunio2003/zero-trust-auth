# Pipeline de CI

Definido en [`ci.yml`](../../.github/workflows/ci.yml). Se ejecuta en cada push, en cualquier rama, y en los pull requests hacia `main`.

| Job | Qué hace | Espera a | ¿Bloquea? |
|---|---|---|---|
| `lint-java` | Checkstyle sobre el código y los tests | — | No, por ahora |
| `lint-python` | Flake8 sobre ml-policy-engine | — | Sí |
| `test-java` | `./gradlew test` en todos los servicios Java | `lint-java` | Sí |
| `test-python` | Pytest sobre ml-policy-engine | `lint-python` | Sí |
| `build-docker` | Construye la imagen de cada servicio modificado | Los dos de tests | Sí |

`lint-java` tiene `continue-on-error: true`: puede mostrar violaciones de estilo sin detener el resto.

## Cuándo se construye una imagen

1. Si el servicio no tiene `Dockerfile`, se salta con un aviso.
2. Si no hay commit anterior con el que comparar, como en una rama nueva, se construye.
3. Si algún archivo de su carpeta cambió, se construye.
4. En otro caso, se salta.

Las imágenes solo se construyen para comprobar que compilan. No se publican en ningún registro.

**Pendiente:** hoy solo api-gateway tiene `Dockerfile`, y espera la raíz del repositorio como contexto, igual que en `docker-compose.yml`. El pipeline le pasa `services/api-gateway`, así que ese build fallará la próxima vez que cambie el servicio.

## Repetirlo en local

```bash
./gradlew checkstyleMain checkstyleTest
./gradlew test
```

Y para Python, con las dependencias instaladas:

```bash
flake8 services/ml-policy-engine/
pytest services/ml-policy-engine/tests/ -v
```

## Si un job falla

Los informes de los tests Java se descargan desde la ejecución, en el artefacto `java-test-reports`. En local quedan en `build/reports/tests/test/index.html`, dentro de cada servicio.
