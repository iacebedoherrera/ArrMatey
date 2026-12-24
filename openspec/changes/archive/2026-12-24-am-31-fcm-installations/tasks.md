# Tasks

## 1. Almacén seguro del relay

- [x] 1.1 Añadir configuración opcional y validada para la clave de inscripción y la clave AES-256; probar ausencia, emparejamiento y formatos inválidos sin romper la configuración existente del relay.
- [x] 1.2 Implementar persistencia cifrada de instalaciones, credenciales de gestión con hash, rotación atómica y revocación; probar que SQLite no contiene tokens en texto claro y que una instalación revocada no aparece entre destinos activos.
- [x] 1.3 Documentar la generación, provisión, copia de seguridad y limitaciones de rotación de ambas claves; revisar que no se añaden secretos a archivos versionados.

## 2. API de instalaciones FCM

- [x] 2.1 Añadir alta idempotente del propietario, renovación y revocación sin rutas de consulta/listado de tokens; probar reintento tras respuesta perdida, credenciales inválidas, aislamiento entre instalaciones, múltiples altas, rotación y revocación.
- [x] 2.2 Validar el esquema y tamaño del cuerpo, exigir JSON y respuestas que no incluyan tokens ni credenciales; probar las respuestas HTTP y errores sin filtraciones.
- [x] 2.3 Documentar rutas, TLS, códigos de respuesta y provisión en `webhookRelay/README.md` y despliegue; verificar `git diff --check`.

## 3. Registro Android resiliente

- [x] 3.1 Generar y guardar URL, clave de alta, ID aleatorio y credencial individual usando Android Keystore antes del primer POST; probar validación HTTPS, reintento con la misma identidad y almacenamiento cifrado.
- [x] 3.2 Implementar el cliente y el worker que consultan el token FCM vigente en ejecución, registran y reintentan sin incluir el token en los datos del trabajo; probar alta, renovación y fallo transitorio con cliente HTTP simulado.
- [x] 3.3 Registrar `FirebaseMessagingService.onNewToken` y una sincronización al iniciar la app; verificar manifiesto, trabajo único y ausencia de tokens o credenciales en logs.
- [x] 3.4 Implementar desconexión que reintenta la revocación y bloquea nuevas altas hasta confirmación; probar confirmación, fallo de red y aislamiento del resto de instalaciones.

## 4. Ajustes y diagnóstico

- [x] 4.1 Añadir ajustes de URL y clave de propietario, estado de registro y retirada; probar validación, persistencia cifrada y que cambiar de relay requiere desconectar primero.
- [x] 4.2 Mantener consulta/copia manual solo en Developer settings y actualizar mensajes de ayuda; revisar recursos base y español y comprobar que la acción manual no guarda ni envía el token.

## 5. Integración y evidencia

- [x] 5.1 Ejecutar `./gradlew spotlessCheck lintDebug :webhookRelay:test :shared:testAndroidHostTest :networking:testAndroidHostTest :composeApp:testDebugUnitTest :composeApp:assembleDebug --continue` y registrar los resultados exactos y cualquier limitación del entorno. Resultado final sobre la base actual de `custom`: `BUILD SUCCESSFUL`, 187 tareas accionables; 622 pruebas entre relay (36), shared (554), networking (6) y composeApp (26), todas aprobadas. `AppLanguageComposeTest` pasó en la ejecución fresca y en la suite completa.
- [x] 5.2 Revisar el diff y los artefactos OpenSpec, verificar `git diff --check` y actualizar AR-32 con decisiones, pruebas ejecutadas y criterios aún pendientes sin cerrar la incidencia.

## Workflow follow-up

- Archivar el cambio OpenSpec solo cuando todas las tareas y criterios verificables estén completos y la evidencia esté registrada.
