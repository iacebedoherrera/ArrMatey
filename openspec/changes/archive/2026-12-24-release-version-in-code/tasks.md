# Tasks

## 1. Especificación

- [x] 1.1 Definir la actualización de `versionName` y `versionCode` en la rama de release y conservar las reglas de validación, base y permisos.

## 2. Workflow

- [x] 2.1 Hacer checkout del commit de `custom` seleccionado por el dispatch.
- [x] 2.2 Actualizar `composeApp/build.gradle.kts`, crear el commit de versión y publicar `release/X.Y.Z` sin sobrescribir una rama existente.
- [x] 2.3 Añadir al resumen de GitHub la rama creada y los valores de versión.
- [x] 2.4 Fijar `actions/checkout` por SHA y evitar credenciales persistentes en el checkout.

## 3. Revisión

- [x] 3.1 Revisar el diff y confirmar el resultado del check de seguridad de workflows.

## Nota de validación

No se ejecutaron tests ni el build Android. El entorno no tiene instalados OpenSpec, actionlint, Ruby ni PyYAML; los artefactos OpenSpec se crearon siguiendo la estructura del repositorio y el workflow se revisó manualmente. `zizmor` pasó tras fijar `actions/checkout` por SHA y desactivar la persistencia de credenciales; Android Status Check pasó y el build Android se omitió por el filtro de rutas.
