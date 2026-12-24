# Design

## Context

El workflow manual crea ramas de release desde `custom` a partir de una versión `X.Y.Z`. La aplicación Android mantiene `versionName` y `versionCode` en `composeApp/build.gradle.kts`; ambos deben estar listos antes de compilar desde la nueva rama.

## Goals / Non-Goals

**Objetivos**

- Mantener la rama nueva basada en el commit exacto seleccionado en el dispatch.
- Actualizar `versionName` con la entrada validada e incrementar `versionCode` desde el valor de ese commit.
- Crear la rama solo si no existe, sin mover una referencia preexistente.

**Fuera de alcance**

- Crear tags, GitHub Releases, paquetes o builds firmados.
- Publicar o desplegar la aplicación.
- Modificar la versión de iOS, que no forma parte del flujo Android actual.

## Decisions

1. **Usar `composeApp/build.gradle.kts` como fuente de versión.** El archivo define el `versionName` y `versionCode` consumidos por la variante Android release.
2. **Usar la entrada `X.Y.Z` como `versionName` e incrementar `versionCode` en uno.** El contador parte del valor en el commit de `custom` seleccionado; mantiene la práctica actual de aumentar el código en cada versión.
3. **Hacer checkout de `GITHUB_SHA`.** Así, el commit de preparación mantiene como padre el commit exacto asociado al dispatch, aunque `custom` avance mientras corre el workflow.
4. **Crear la rama con un push condicionado a que la referencia remota no exista.** Se usa una lease vacía para que la operación falle si `release/X.Y.Z` ya existe, incluso si un push normal podría avanzar una rama que apuntase al commit base.
5. **Mantener `contents: write` solo en el job y no persistir las credenciales de checkout.** La acción de checkout se fija por SHA y usa `persist-credentials: false`; `GH_TOKEN` autentica `gh auth setup-git`, que configura Git para el push sin guardar el token en `.git/config`.

## Risks / Trade-offs

- `versionCode` se calcula desde el commit base. Si se preparan varias ramas desde el mismo `custom` sin integrar la actualización anterior, esas ramas pueden recibir el mismo siguiente `versionCode`.
- Las reglas del repositorio deben permitir al token integrado crear ramas `release/*`.

## Migration Plan

No requiere migración. Tras incorporar el workflow actualizado a `custom`, se inicia desde Actions, se selecciona `custom` y se introduce la versión deseada. La rama resultante contiene el cambio de versión.

## Open Questions

Ninguna.
