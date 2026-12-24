# Tasks

## 1. Aplicación de prueba aislada

- [x] 1.1 Añadir `:fcmPrototype`, su package exclusivo y Firebase Messaging estable `26.0.3`; aplicar Google Services `4.6.0` solo con configuración local y verificar que el build script acepta su ausencia.
- [x] 1.2 Añadir actividad, permiso runtime, canal genérico y servicio FCM solo al manifiesto de prueba; validar el XML y verificar por diff que no se modifica el manifiesto de `composeApp`.

## 2. Contrato sintético y pruebas

- [x] 2.1 Implementar parser estricto para esquema e identificador sintéticos, junto al procesador que solo emite texto genérico; verificar con tests JVM aceptación, rechazo y ausencia de campos entrantes en la notificación.
- [x] 2.2 Enlazar el servicio FCM al mapa de datos recibido por callback y documentar que su guard de `notification` no intercepta la bandeja del sistema; verificar que no se afirma validar esa ruta ni acceder/loggear/persistir tokens.

## 3. Evidencia AM-09

- [x] 3.1 Actualizar `docs/audits/AM-09.md` con estado de dependencias oficiales, dispositivo/versión/permisos confirmados, pruebas ejecutadas y configuración/sender que faltan; verificar que no contiene IP, códigos temporales ni secretos.

## 4. Integración local

- [x] 4.1 Ejecutar strict validation de OpenSpec, tests JVM, intentar el test/build Android sin Firebase local y ejecutar `git diff --check`; registrar cualquier SDK faltante y dejar el cambio sin archivar.

## 5. Android CI

- [x] 5.1 Añadir `fcmPrototype/**` a la detección de rutas y ejecutar `:fcmPrototype:testDebugUnitTest` y `:fcmPrototype:assembleDebug` si cambia el módulo; verificar sintaxis del workflow y condiciones de ejecución sin tocar el workflow de iOS.
