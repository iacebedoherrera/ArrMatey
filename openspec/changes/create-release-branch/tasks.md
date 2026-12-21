# Tasks

## 1. Especificación

- [x] 1.1 Definir el disparador manual, la validación `X.Y.Z`, la rama base `custom`, el destino `release/X.Y.Z` y los permisos mínimos.

## 2. Workflow

- [x] 2.1 Añadir el workflow manual con entrada de versión obligatoria y validación estricta.
- [x] 2.2 Crear la referencia `release/X.Y.Z` desde `GITHUB_SHA` solo cuando el dispatch se inicia desde `custom`.
- [x] 2.3 Conceder `contents: write` únicamente al job que crea la referencia.

## 3. Revisión

- [x] 3.1 Revisar el diff para confirmar el rechazo de versiones inválidas, la protección ante ramas existentes y la ausencia de cambios fuera del workflow y OpenSpec.

## Nota de validación

No se ejecutó el workflow en GitHub; la comprobación de la creación real requiere iniciar una ejecución en el repositorio una vez incorporado el workflow a `custom`.
