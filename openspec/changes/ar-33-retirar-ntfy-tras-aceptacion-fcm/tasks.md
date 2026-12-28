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
- [ ] 3.4 Documentar checks de salud, inventario de versiones instaladas, rollback, ventana de conservación y limpieza posterior de secretos y datos externos. Falta que el operador aporte el inventario y acuerde la ventana.
- [ ] 3.5 Verificar con el operador el firewall y la ruta de salida allowlist ya configurada para webhookRelay en el despliegue del homelab; el smoke test local de entrada no acredita publicación FCM.

## 4. Validación y entrega

- [ ] 4.1 Ejecutar las validaciones Android y relay indicadas por AGENTS.md y revisar que el diff no contiene secretos ni cambios de FCM fuera del alcance.
- [x] 4.2 Abrir una PR draft hacia custom, enlazarla en Kandev y Jira, registrar las validaciones disponibles y mantener el cambio sin archivar mientras haya bloqueos o intervención pendiente.
- [ ] 4.3 Archivar OpenSpec, fusionar la PR y mover AR-33 a «Listo» solo cuando todos los criterios estén demostrados y no queden bloqueos ni intervención necesaria.
