# Tasks

## 1. Preparar el servicio JVM

- [x] 1.1 Añadir `webhookRelay` a Gradle, con Ktor Server, SQLite JDBC, aplicación ejecutable y configuración externa; verificar que Gradle resuelve el módulo.
- [x] 1.2 Documentar variables obligatorias y ejecución local en la guía del servicio; verificar que los nombres coinciden con la configuración que carga la aplicación.

## 2. Normalizar eventos por versión

- [x] 2.1 Implementar modelo y normalizadores de Radarr 7.x y Sonarr 4.x para Grab, Import, Upgrade, incidencias, interacción manual y aliases de fallo; verificar el mapeo con pruebas unitarias.
- [x] 2.2 Añadir fixtures JSON versionados para cada tipo admitido en ambas instancias y casos `Test`/payload inválido; verificar que cada fixture se carga y produce el tipo esperado.
- [x] 2.3 Implementar IDs de evento y correlación aislados por servicio/instancia, separando fin de descarga, Import y PlexIndexed; verificar reenvíos y eventos con IDs iguales entre instancias.

## 3. Recibir webhooks con seguridad

- [x] 3.1 Implementar ruta por servicio/instancia, Basic Auth en tiempo constante, límite de 256 KiB y errores genéricos; verificar autenticación, método, tipo de contenido, JSON inválido y cuerpo excesivo con pruebas HTTP.
- [x] 3.2 Asegurar que petición, error y respuesta excluyen secretos, encabezados, payload original, rutas y mensajes libres; verificarlo con pruebas que inyectan valores centinela sensibles.

## 4. Persistir y reintentar entregas

- [x] 4.1 Persistir evento reducido y outbox SQLite de forma transaccional e idempotente; verificar recuperación, duplicados y que no existe columna de payload original.
- [x] 4.2 Implementar publicación ntfy y worker con backoff acotado y estado final; verificar reintento tras fallo temporal y recuperación tras reinicio con una publicación falsa.

## 5. Validar integración

- [x] 5.1 Ejecutar `./gradlew :webhookRelay:test :webhookRelay:spotlessCheck` y corregir los fallos; registrar el resultado exacto.
- [x] 5.2 Ejecutar validación estricta OpenSpec y los checks Android requeridos por los filtros del workflow cuando proceda; registrar resultados y límites del entorno.

## Resultados de validación

- `./gradlew :webhookRelay:test :webhookRelay:spotlessCheck`: correcto.
- `npx --yes @fission-ai/openspec@latest validate am10-webhook-event-model --strict`: correcto.
- `./gradlew spotlessCheck lintDebug :webhookRelay:test :shared:testAndroidHostTest :networking:testAndroidHostTest :composeApp:testDebugUnitTest :composeApp:assembleDebug --continue`: no se pudo configurar porque este entorno no tiene Android SDK (`ANDROID_HOME` y `ANDROID_SDK_ROOT` vacías); Gradle informa que falta la ubicación del SDK en `:composeApp:lintReportDebug`.
- `git diff --check`: correcto.
