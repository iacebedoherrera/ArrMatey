# release-branch Specification

## Purpose

Definir la creación manual de ramas de release desde la rama estable `custom` del fork, con la versión de la aplicación preparada en el código.

## Requirements

### Requirement: Crear manualmente una rama de release desde custom

El workflow SHALL ofrecer una entrada obligatoria de versión y SHALL crear `release/X.Y.Z` desde el commit de `custom` seleccionado al iniciar la ejecución. El commit de preparación SHALL establecer `versionName` a `X.Y.Z` e incrementar `versionCode` en uno respecto al valor de ese commit.

#### Scenario: Se introduce una versión válida desde custom

- **WHEN** una persona inicia el workflow desde `custom` e introduce una versión válida `X.Y.Z`
- **THEN** se crea `release/X.Y.Z` con un commit basado en el commit seleccionado de `custom`, `versionName` igual a `X.Y.Z` y `versionCode` incrementado en uno

#### Scenario: El workflow se inicia desde otra rama

- **WHEN** una persona inicia el workflow desde una rama distinta de `custom`
- **THEN** el job de creación no se ejecuta

### Requirement: Validar el formato de la versión

El workflow SHALL aceptar únicamente tres componentes numéricos separados por puntos, sin ceros iniciales salvo el valor `0`, y SHALL rechazar otros formatos antes de solicitar la creación de la rama.

#### Scenario: La entrada no cumple X.Y.Z

- **WHEN** la entrada contiene un prefijo, sufijo, componente ausente, componente no numérico o cero inicial
- **THEN** la ejecución falla antes de crear una referencia

### Requirement: No reemplazar ramas existentes

La creación SHALL fallar si `release/X.Y.Z` ya existe y SHALL conservar la referencia existente sin modificarla.

#### Scenario: La rama solicitada ya existe

- **WHEN** se introduce una versión cuya rama `release/X.Y.Z` ya existe
- **THEN** la solicitud de creación falla y la rama existente mantiene su referencia

### Requirement: Limitar permisos de escritura

El workflow SHALL usar permisos vacíos por defecto y SHALL conceder al job creador únicamente `contents: write` para crear la referencia.

#### Scenario: El job creador recibe permisos mínimos
- **WHEN** el workflow ejecuta la creación de una rama de release
- **THEN** solo el job creador recibe `contents: write` y los demás jobs conservan permisos vacíos
