# Proposal

## Why

El workflow crea `release/X.Y.Z`, pero deja `versionName` y `versionCode` con los valores de la rama base. Los artefactos compilados desde la rama de release pueden así mostrar una versión distinta de la elegida al iniciar el workflow.

## What Changes

- Partir del commit exacto de `custom` que inició el workflow.
- Escribir la versión solicitada en `versionName` e incrementar `versionCode` en `composeApp/build.gradle.kts`.
- Crear `release/X.Y.Z` con un commit que contenga esos cambios y rechazar la operación si la referencia ya existe.

## Capabilities

### Modified Capabilities

- `release-branch`: la rama de release prepara también la versión de la aplicación.

## Impact

El cambio afecta a `.github/workflows/create-release-branch.yml`, a la configuración Android en `composeApp/build.gradle.kts` modificada por el workflow y a los artefactos OpenSpec. No añade secretos ni publica builds.
