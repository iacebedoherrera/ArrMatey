# Tasks

## 1. Automatización de release

- [x] 1.1 Añadir el dispatch manual de build firmado con publicación desactivada por defecto, uso del environment existente, validación de paquete/versión/firma y generación de `SHA256SUMS`; verificar el workflow con `actionlint`.
- [x] 1.2 Añadir un job de publicación con `contents: write` separado, condicionado a `publish=true` y a un tag `vX.Y.Z` existente; comprobar con `actionlint` y revisión del YAML que nunca crea el tag.

## 2. Material de release y migración

- [x] 2.1 Preparar las notas de la candidata `v1.2.4` con cambios visibles, package ID y estado no publicado; verificar versión e identificador contra Gradle.
- [x] 2.2 Documentar instalación manual, Obtainium, hash, export/import, package ID distinto, downgrade y disponibilidad real de rollback; contrastar cada dato con el código y los tags/release del fork.
- [x] 2.3 Añadir desde README un enlace claro a la feed y guía de Android personalizada; verificar rutas relativas y enlaces al repositorio del fork.

## 3. Validación y seguimiento

- [x] 3.1 Ejecutar `openspec validate --strict` y `actionlint`; intentar el build Android de release y registrar los límites de JDK/secretos locales.
- [x] 3.2 Registrar en Jira el commit/PR, evidencias, decisiones y criterios que sigan pendientes; mantener Jira en curso mientras falten publicación autorizada, rollback instalable o prueba en dispositivo.

## Workflow follow-up

- Tras integrar en `custom`, ejecutar la preparación firmada con aprobación del environment y probar instalación/actualización en Android con Obtainium; guardar el resultado antes de publicar.
- Antes de aprobar la primera release personalizada, resolver que el fork todavía no tiene una APK estable anterior con el mismo package ID y signer. No presentar `v1.2.3` upstream como rollback compatible.
- Ejecutar la publicación solo después de autorización explícita y desde el tag ya existente; luego archivar este cambio OpenSpec tras revisar la implementación y la evidencia.
