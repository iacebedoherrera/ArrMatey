# Proposal

## Why

ArrMatey ya tiene recepción de eventos por FCM y el relay conserva ambos transportes. El 28-12-2026 AR-29 se movió a «Listo». Su comentario de cierre (Jira, comentario 10077) registra la confirmación directa del responsable de que ejecutó la matriz en una versión instalada y confirmó la recepción en el móvil. El mismo comentario aclara que no se aportan métricas, identificadores de evento ni logs adicionales; este cambio no inventa esos datos ni presenta un acuse HTTP como prueba de recepción en el teléfono.

Una respuesta HTTP satisfactoria de FCM solo acredita aceptación de la solicitud, no entrega ni presentación en el móvil. La aceptación documentada por AR-29 abre la puerta de implementación; la retirada conserva igualmente un rollback operativo y no convierte un acuse HTTP en evidencia de dispositivo.

## What Changes

- Usar el cierre documentado por el responsable de AR-29 como puerta para iniciar la retirada y preservar la distinción entre aceptación HTTP y recepción en el dispositivo.
- Después de la aceptación, retirar el cliente, la interfaz, el sondeo, la configuración, el parser y el publicador ntfy, junto con el servicio, las ACL, los tópicos, volúmenes y rutas exclusivas de ntfy.
- Mantener webhookRelay, sus rutas autenticadas de Radarr y Sonarr, el outbox y el registro FCM de instalaciones.
- Conservar preferencias por instancia y evento, permiso POST_NOTIFICATIONS, canales Android estables, historial y deduplicación persistente; migrar el ledger antiguo antes de limpiar preferencias ntfy.
- Mantener WorkManager porque los workers de instalación y de eventos FCM todavía lo usan.
- Documentar salud del relay, rollback de la aplicación y del despliegue y limpieza de secretos antes de apagar el servicio privado.

## Capabilities

### New Capabilities

- notification-transport-retirement: puerta de aceptación, retirada segura, continuidad de los webhooks FCM y limpieza operativa.

### Modified Capabilities

- android-notifications: cambiar la recepción remota final de ntfy a FCM y preservar el historial y la deduplicación.
- fcm-event-transport: conservar identidad, preferencias y deduplicación sin depender de un transporte paralelo.
- private-notification-transport: retirar los requisitos exclusivos del servicio ntfy una vez satisfecha la puerta de aceptación.

## Impact

El cambio afecta composeApp, shared, webhookRelay, webhookRelay/deploy, pruebas, recursos localizados y documentación. La limpieza Android versionada solo elimina preferencias ntfy antiguas después de migrar el ledger. La limpieza del host privado, sus volúmenes y secretos requiere una operación posterior del responsable.

## Aceptación de AR-29

AR-29 está «Listo». El comentario 10077 registra que el responsable confirma la matriz E2E y la recepción FCM en el móvil para foreground/background, permisos/preferencias, duplicados, TTL/prioridad, recuperación de red, Doze y force-stop. El cierre es la aceptación registrada disponible; no se atribuyen logs, IDs correlacionables ni métricas que el comentario indica que no se aportaron.
