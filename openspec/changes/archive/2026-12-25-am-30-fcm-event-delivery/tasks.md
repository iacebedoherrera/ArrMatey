# Tasks

## 1. Esquema y mapeo

- [x] 1.1 Implementar el sobre data-only `arrmatey.event.v1` con lista explícita de campos permitidos y pruebas de mapeo para Grab, Import, Upgrade y errores normalizados.
- [x] 1.2 Probar que el `eventId` y el contenido del sobre permanecen estables en reintentos, y que no se filtran IDs internos, rutas, texto libre ni metadatos ajenos al contrato.

## 2. Cliente FCM HTTP v1

- [x] 2.1 Implementar configuración de proyecto y credencial de servicio protegida, autorización OAuth con scope FCM y pruebas locales que verifiquen el Bearer y el endpoint sin credenciales reales.
- [x] 2.2 Implementar solicitud Android data-only con prioridad `NORMAL` y TTL `86400s`; probar el JSON exacto y los límites del sobre.
- [x] 2.3 Clasificar respuestas FCM transitorias, permanentes y de token no registrado, honrar `Retry-After`, y probar la invalidación sanitizada por ID de instalación.

## 3. Outbox y operación

- [x] 3.1 Cambiar el estado de éxito a aceptación del transporte con migración SQLite compatible; probar reinicio, reintento acotado y estado terminal observable.
- [x] 3.2 Documentar configuración de prueba, provisión/rotación de secretos, límites de entrega, significado del estado y rollback; comprobar que Compose no copia la clave a la imagen.

## 4. Integración de instalaciones

- [x] 4.1 Adaptar el registro de instalaciones de AR-32, integrado ya en `custom`, para enumerar destinos activos y revocar por ID cuando FCM confirme que el token no está registrado; probar que un token rotado no se invalida por una respuesta obsoleta y que el token invalidado deja de recibir envíos.
- [x] 4.2 Conectar el publicador al dispatcher de producción y procesar mensajes en Android con preferencias y deduplicación persistente compartidas entre transportes. Las pruebas usan HTTP local y no afirman recepción en un dispositivo real por el mero acuse de FCM.

## 5. Validación y entrega

- [x] 5.1 Ejecutar `openspec validate am-30-fcm-event-delivery --strict`, el comando Gradle compartido de `AGENTS.md` y `git diff --check`; Gradle terminó en `BUILD SUCCESSFUL`, con lint, suites de tests y APK Debug.
- [x] 5.2 Revisar el diff final, subir los cambios a la PR n.º 31 hacia `custom`, reconciliar su vínculo en Kandev y registrar en AR-31 evidencia y resultados de validación.
