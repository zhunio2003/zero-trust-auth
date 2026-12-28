# ZeroTrust Auth — Sitio web

Sitio del proyecto en español e inglés, hecho con [Astro](https://docs.astro.build) y [Starlight](https://starlight.astro.build). Está en desarrollo: la portada y la documentación todavía son una base.

## Rutas

| Ruta | Contenido | Archivos |
|---|---|---|
| `/` y `/es/` | Portada, con páginas propias | `src/pages/` |
| `/docs/` y `/es/docs/` | Documentación, a cargo de Starlight | `src/content/docs/docs/` y `src/content/docs/es/docs/` |

El inglés es el idioma por defecto y no lleva prefijo en la URL.

## Comandos

Se ejecutan desde esta carpeta, con [pnpm](https://pnpm.io):

| Comando | Qué hace |
|---|---|
| `pnpm install` | Instala las dependencias |
| `pnpm dev` | Levanta el servidor de desarrollo en `localhost:4321` |
| `pnpm check` | Revisa los tipos de los archivos `.astro` y TypeScript |
| `pnpm build` | Genera el sitio en `dist/` |
| `pnpm preview` | Sirve en local lo que generó `build` |

Usa pnpm y no npm: `pnpm-workspace.yaml` aplica reglas de seguridad que npm no lee. Por ejemplo, no instala versiones publicadas hace menos de 7 días.

## Cómo añadir contenido

- **Un texto de la portada:** agrégalo en los dos idiomas en `src/i18n/ui.ts`. Si falta uno, `pnpm check` da error.
- **Una página de documentación:** crea el archivo en las dos carpetas de docs y añade su ruta al `sidebar` de `astro.config.mjs`.
