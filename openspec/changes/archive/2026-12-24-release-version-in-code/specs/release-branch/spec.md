# Release branch specification

## Purpose

Definir la creación manual de ramas `release/X.Y.Z` desde la rama estable `custom`, con la versión de la aplicación preparada en el código.

## MODIFIED Requirements

### Requirement: Crear manualmente una rama de release desde custom

El workflow SHALL ofrecer una entrada obligatoria de versión y SHALL crear `release/X.Y.Z` desde el commit de `custom` seleccionado al iniciar la ejecución. El commit de preparación SHALL establecer `versionName` a `X.Y.Z` e incrementar `versionCode` en uno respecto al valor de ese commit.

#### Scenario: Se introduce una versión válida desde custom

- **WHEN** una persona inicia el workflow desde `custom` e introduce una versión válida `X.Y.Z`
- **THEN** se crea `release/X.Y.Z` con un commit basado en el commit seleccionado de `custom`, `versionName` igual a `X.Y.Z` y `versionCode` incrementado en uno

#### Scenario: El workflow se inicia desde otra rama

- **WHEN** una persona inicia el workflow desde una rama distinta de `custom`
- **THEN** el job de creación no se ejecuta
