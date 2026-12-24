# Tasks

## 1. Esquema y mapeo

- [ ] 1.1 Implementar el sobre data-only `arrmatey.event.v1` con lista explícita de campos permitidos y pruebas de mapeo para Grab, Import, Upgrade y errores normalizados.
- [ ] 1.2 Probar que el `eventId` y el contenido del sobre permanecen estables en reintentos, y que no se filtran IDs internos, rutas, texto libre ni metadatos ajenos al contrato.

## 2. Cliente FCM HTTP v1

- [ ] 2.1 Implementar configuración de proyecto y credencial de servicio protegida, autorización OAuth con scope FCM y pruebas locales que verifiquen el Bearer y el endpoint sin credenciales reales.
- [ ] 2.2 Implementar solicitud Android data-only con prioridad `NORMAL` y TTL `86400s`; probar el JSON exacto y los límites del sobre.
- [ ] 2.3 Clasificar respuestas FCM transitorias, permanentes y de token no registrado, honrar `Retry-After`, y probar la invalidación sanitizada por ID de instalación.

## 3. Outbox y operación

- [ ] 3.1 Cambiar el estado de éxito a aceptación del transporte con migración SQLite compatible; probar reinicio, reintento acotado y estado terminal observable.
- [x] 3.2 Documentar configuración de prueba, provisión/rotación de secretos, límites de entrega, significado del estado y rollback; comprobar que Compose no copia la clave a la imagen.

## 4. Integración de instalaciones (bloqueada por AR-32)

- [ ] 4.1 Adaptar el registro de instalaciones de AR-32 para enumerar destinos activos y revocar por ID cuando FCM confirme que el token no está registrado; probar que los revocados no reciben envíos. No iniciar hasta integrar AR-32 en `custom`.
- [ ] 4.2 Conectar el publicador al dispatcher de producción y validar la entrega a instalaciones registradas y la deduplicación del cliente. No marcar como completada antes de validar AR-32.

## 5. Validación y entrega

- [x] 5.1 Ejecutar validación estricta OpenSpec, intentar los checks Gradle compartidos de `AGENTS.md` y verificar `git diff --check`; registrar que Gradle no pudo arrancar porque falta JDK/`java`.
- [x] 5.2 Revisar el diff, abrir la PR en borrador n.º 31 hacia `custom`, enlazarla en Kandev y registrar en AR-31 evidencia, alcance bloqueado y resultados de validación.
