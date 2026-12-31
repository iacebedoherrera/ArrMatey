# Design

## Context

`custom` prepara `versionName=1.2.4`, `versionCode=45` y `applicationId=io.github.iacebedoherrera.arrmatey`. El tag público `v1.2.3` conserva `com.dnfapps.arrmatey` y `versionCode=44`; el fork no tiene GitHub Releases. El environment `arrmatey-firebase-release` ya tiene un aprobador requerido y los secretos de firma/configuración de release. En este checkout no hay JDK, keystore ni `adb`.

## Goals / Non-Goals

**Goals:**

- Preparar una APK firmada verificable desde Actions con los secretos existentes.
- Publicar solo desde un tag `vX.Y.Z` existente, con una elección explícita y un paso de aprobación del environment.
- Adjuntar APK, SHA-256 y notas legibles por Obtainium, conservando releases anteriores.
- Explicar la instalación separada desde upstream, importación de configuración y límites del rollback.

**Non-Goals:**

- Crear o publicar un tag, GitHub Release o APK en este cambio.
- Cambiar la versión, el identificador de paquete, la clave de firma o el esquema de datos.
- Afirmar compatibilidad de actualización directa desde el APK upstream.
- Dar por validada la instalación física/Obtainium sin un dispositivo Android.

## Decisions

1. **Usar un workflow `workflow_dispatch` con `publish=false` por defecto.** La preparación puede subir una APK firmada como artefacto temporal de Actions. Para publicar, quien ejecuta la acción debe seleccionar `publish=true`, escoger el tag ya existente `vX.Y.Z` y superar la aprobación requerida por `arrmatey-firebase-release`. Así el workflow no crea tags ni publica automáticamente al integrar la PR.
2. **Reutilizar los secretos del environment de release existente.** El job de compilación usa `ANDROID_KEYSTORE_BASE64`, `ANDROID_STORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD` y `GOOGLE_SERVICES_JSON`. No necesita `FIREBASE_SERVICE_ACCOUNT_JSON`, grupos de testers ni una distribución Firebase. `contents: read` se mantiene en compilación; un job separado recibe `contents: write` solo para crear la Release.
3. **Validar tag, versión y APK antes de publicar.** El tag debe ser `vX.Y.Z`, coincidir con `versionName` y existir ya en el repositorio. La salida debe ser el package ID personalizado, una firma válida, una versión Android coherente, `SHA256SUMS` y `docs/releases/vX.Y.Z.md`. La creación de una Release usa verificación de tag y falla si ya existe; no actualiza ni elimina releases anteriores.
4. **Nombrar el APK de forma predecible para Obtainium.** La Release incluirá un único asset instalable terminado en `.apk`, junto a `SHA256SUMS`. La URL del repositorio del fork será el origen de Obtainium; la compatibilidad del parser está documentada por el proyecto, pero necesita una prueba de dispositivo tras la primera publicación.
5. **Tratar el estado previo como una limitación comprobada.** `v1.2.3` es un tag de código upstream y no tiene Release APK en el fork; además, usa otro `applicationId`. No puede presentarse como rollback de la app personalizada. La guía conservará las Releases futuras y describirá exportar/importar ajustes, pero la primera APK personalizada no tendrá una versión anterior equivalente para instalar.
6. **No cambiar el flujo de versionado de ramas.** `create-release-branch.yml` sigue siendo el mecanismo existente para preparar una versión; este workflow solo verifica y entrega el commit etiquetado. La candidata actual documentada es `1.2.4`, sin modificar ahora el tag ni el contador.

## Risks / Trade-offs

- [El environment admite aprobación y protege los secretos] → El job de firma usa `arrmatey-firebase-release`; una aprobación queda asociada a la ejecución. El flujo manual conserva el valor de publicación desactivado por defecto.
- [No hay una APK personalizada anterior para rollback] → No declarar satisfecho ese criterio. Antes de llamar estable a una release, documentar esta limitación y mantener el APK anterior de cada versión personalizada posterior.
- [`applicationId` distinto evita instalar encima de upstream] → Explicar instalación paralela y migración mediante export/import en lugar de prometer transferencia automática de datos.
- [La prueba requiere dispositivo y Obtainium instalado] → La CI demuestra build, firma y checksum; la comprobación de instalación/actualización permanece pendiente hasta disponer de dispositivo.

## Migration Plan

1. Integrar la PR en `custom` y revisar el workflow, las notas y la guía.
2. Tras autorización, preparar una rama/tag de release mediante el flujo existente; compilar primero con `publish=false` y revisar APK, firma, versión y hash.
3. Probar instalación limpia, actualización desde una APK personalizada anterior y alta en Obtainium en Android. Registrar modelo/Android, resultado y hashes.
4. Solo con aprobación explícita, ejecutar desde `vX.Y.Z` con `publish=true`. El release workflow adjunta APK, hash y changelog; no crea el tag.
5. Para rollback, seleccionar el asset de una Release personalizada anterior, exportar ajustes antes de cambiar de versión y comprobar la política de downgrade de Android. No borrar la Release anterior.

## Open Questions

- La primera Release personalizada no tiene versión estable anterior con el mismo package ID y signer. El propietario debe aceptar este riesgo antes de aprobar su publicación; las Releases siguientes sí pueden conservar el artefacto anterior.
