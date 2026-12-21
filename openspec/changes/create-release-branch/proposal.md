# Proposal

## Why

El fork no dispone de un flujo manual para preparar ramas de release con una versión elegida por quien realiza la publicación. Crear esas ramas a mano hace más fácil partir de una rama incorrecta o introducir versiones inconsistentes.

## What Changes

- Añadir un workflow de GitHub Actions ejecutable manualmente desde `custom`.
- Pedir una versión `X.Y.Z`, validarla y crear `release/X.Y.Z` desde el commit de `custom` que inició la ejecución.
- Limitar el token del workflow al permiso de escritura de contenido necesario para crear la referencia.

## Capabilities

### New Capabilities

- `release-branch`: creación manual de ramas `release/X.Y.Z` desde la rama estable `custom`.

### Modified Capabilities

Ninguna.

## Impact

El cambio afecta a un nuevo workflow en `.github/workflows/` y a sus artefactos OpenSpec. No modifica la aplicación ni requiere secretos de repositorio.
