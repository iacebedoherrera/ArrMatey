# Design

## Context

El fork usa `custom` como rama estable. Los workflows manuales existentes restringen sus jobs de publicación a esa rama y declaran permisos vacíos a nivel global, concediendo permisos concretos solo en el job que los necesita.

## Goals / Non-Goals

**Objetivos**

- Crear desde GitHub Actions una rama `release/X.Y.Z` usando una versión introducida al iniciar el workflow.
- Validar la versión antes de pedir al API de GitHub que cree la rama.
- Crear la rama desde el commit de `custom` asociado a la ejecución y rechazar la operación si la referencia ya existe.
- Mantener el acceso del token limitado a `contents: write` en el job creador.

**Fuera de alcance**

- Crear tags, GitHub Releases, paquetes o builds firmados.
- Elegir otra rama base o automatizar la publicación de una versión.

## Decisions

1. **Usar `workflow_dispatch` con una entrada obligatoria `version`.** La versión no tendrá valor predeterminado para que quien inicia la acción la introduzca explícitamente.
2. **Aceptar el formato numérico estricto `X.Y.Z`.** Cada componente debe ser un entero no negativo sin ceros iniciales, salvo el propio `0`. No se admite un prefijo `v`, sufijos ni texto adicional.
3. **Usar `release/X.Y.Z` como nombre de rama.** La referencia se crea con la API de GitHub usando `GITHUB_SHA`, que en una ejecución permitida corresponde al commit seleccionado de `custom`. La API crea una referencia nueva y falla si ya existe, sin sobrescribirla.
4. **Restringir la ejecución a `custom`.** El job solo se ejecuta cuando el dispatch selecciona `refs/heads/custom`; las demás ramas no pueden crear ramas de release mediante este workflow.
5. **Usar el token integrado de GitHub.** El workflow parte de `permissions: {}` y el job concede únicamente `contents: write`. No se necesita checkout ni secreto adicional para crear la referencia.

## Risks / Trade-offs

- GitHub debe permitir ejecutar manualmente el workflow desde `custom`; si se selecciona otra rama, el job queda omitido.
- La creación requiere que el repositorio permita al token integrado escribir contenido. Las reglas de protección que bloqueen nuevas ramas también pueden impedirla.
- Una entrada inválida o una rama ya existente hará fallar la ejecución y no cambiará referencias existentes.

## Migration Plan

No requiere migración. Tras incorporar el workflow a `custom`, se inicia desde Actions, se selecciona `custom` y se introduce la versión deseada. La rama resultante es `release/X.Y.Z`.

## Open Questions

Ninguna.
