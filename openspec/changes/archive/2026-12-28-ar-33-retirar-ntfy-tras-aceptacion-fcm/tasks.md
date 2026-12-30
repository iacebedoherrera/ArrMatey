# Tasks

## 1. Puerta e inventario

- [x] 1.1 Verificar que la rama parte de custom e inventariar los puntos Android, relay, Compose/Caddy y pruebas; documentar referencias a configuración externa sin acceder ni editar valores secretos.
- [x] 1.2 Confirmar el cierre de AR-29 y su aceptación E2E registrada en Jira el 2026-12-28 (comentario 10077: versión instalada, matriz completa y recepción FCM en móvil; sin añadir métricas/logs no aportados).

## 2. Retirada Android después de AR-29

- [x] 2.1 Eliminar la tarjeta, cliente, worker, scheduler, almacén de configuración y parser ntfy; retirar planificación ntfy de arranque.
- [x] 2.2 Migrar y confirmar el ledger legacy antes de limpiar las preferencias, el cursor, el token cifrado y su clave Keystore; reintentar la eliminación de la clave si falla.
- [x] 2.3 Mantener preferencias por instancia/evento, historial, canales, permiso de notificaciones, workers FCM y WorkManager; retirar textos de ntfy.
- [x] 2.4 Añadir pruebas para migración, deduplicación conservada, permiso POST_NOTIFICATIONS, preferencias y recepción de mensajes FCM tras actualizar desde una versión ntfy.

## 3. Relay y despliegue

- [x] 3.1 Retirar NtfyPublisher, selección/configuración ntfy y sus pruebas, manteniendo normalización, outbox, webhook y registro/publicación FCM.
- [x] 3.2 Desacoplar el relay del namespace de ntfy y conservar en Caddy health, Radarr, Sonarr y /fcm/installations.
- [x] 3.3 Quitar servicio, ACL, tópico, puertos/rutas y volúmenes exclusivos de ntfy; adaptar el smoke test y la generación de configuración CI.
- [x] 3.4 Documentar checks de salud, migración, rollback y limpieza externa. El operador confirma que todas las instalaciones activas migraron, que ntfy y sus ACL/tópicos/tokens/secretos se retiraron, y que el rollback será mediante una actualización posterior. No hay lista detallada de versiones ni ventana temporal separada; no se inventan.
- [x] 3.5 Confirmar con el operador el relay desplegado y funcionando en el homelab. El código mantiene la salida allowlist hacia FCM/OAuth; no se aportó una exportación independiente del firewall del host.

## 4. Validación y entrega

- [x] 4.1 Validar Android y relay mediante Android CI en el commit `9d01060415ba4e29856791887b41925361406f84` (run `52352430053`: lint, tests, build, smoke test y status check correctos) y revisar que el diff no contiene secretos ni cambios de FCM fuera del alcance.
- [x] 4.2 Abrir una PR draft hacia custom, enlazarla en Kandev y Jira, registrar las validaciones disponibles y mantener el cambio sin archivar mientras haya bloqueos o intervención pendiente.
- [x] 4.3 Confirmar que todos los criterios están demostrados y no queda intervención necesaria; se autoriza archivar OpenSpec, fusionar la PR y mover AR-33 a «Listo».
