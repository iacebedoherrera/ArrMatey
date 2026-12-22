# Tasks

## 1. Especificación

- [x] 1.1 Definir la actualización de `versionName` y `versionCode` en la rama de release y conservar las reglas de validación, base y permisos.

## 2. Workflow

- [x] 2.1 Hacer checkout del commit de `custom` seleccionado por el dispatch.
- [x] 2.2 Actualizar `composeApp/build.gradle.kts`, crear el commit de versión y publicar `release/X.Y.Z` sin sobrescribir una rama existente.
- [x] 2.3 Añadir al resumen de GitHub la rama creada y los valores de versión.

## 3. Revisión

- [x] 3.1 Revisar el diff y whitespace con `git diff --check` sin ejecutar el build Android.

## Nota de validación

No se ejecutaron tests ni el build Android. El entorno no tiene instalados OpenSpec, actionlint, Ruby ni PyYAML; los artefactos OpenSpec se crearon siguiendo la estructura del repositorio y el workflow se revisó manualmente.
