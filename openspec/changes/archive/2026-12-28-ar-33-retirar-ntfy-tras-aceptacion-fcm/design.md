# Design

## Context

La rama de trabajo parte del mismo commit que custom. La aplicación programa sondeos ntfy al arrancar, guarda URL, tópico, cursor y token cifrado en preferencias privadas, y usa un ledger persistente para deduplicar eventos. La ruta FCM ya comparte el procesador local, el ledger, los canales, el permiso de Android y WorkManager.

El relay recibe eventos normalizados de Radarr y Sonarr y elegía ntfy o FCM con NOTIFICATION_TRANSPORT. Este cambio retira esa selección y configura el relay solo con FCM. Compose ya no inicia ntfy y Caddy envía las rutas conservadas directamente a webhookRelay.

El 28-12-2026 AR-29 se cerró como «Listo». El comentario 10077 registra la confirmación del responsable de la matriz E2E en una versión instalada y la recepción FCM en el móvil; también dice que no se adjuntan logs, métricas ni IDs correlacionables. Se toma el cierre registrado como la puerta autorizada, sin añadir evidencia ausente.

## Goals / Non-Goals

**Goals:** retirar ntfy solo tras la aceptación física de FCM; mantener webhooks y registro FCM; conservar el comportamiento local de notificaciones y la deduplicación; dejar un rollback practicable y limpiar secretos de forma verificable.

**Non-Goals:** afirmar entrega a partir de una respuesta HTTP de FCM, inventar pruebas físicas, cambiar la arquitectura de FCM, limpiar secretos del host privado sin acceso del operador o retirar WorkManager mientras queden workers FCM.

## Decisions

- **Puerta de aceptación:** AR-29 figura como «Listo» y su comentario 10077 registra la confirmación directa del responsable de una matriz E2E satisfactoria en versión instalada, incluida recepción en el teléfono. El comentario no aporta IDs correlacionables, métricas ni logs detallados; este cambio registra ese límite sin sustituir la confirmación por un acuse HTTP. La matriz cubre foreground/background, red y reconexión, repetición/deduplicación, TTL, permiso y preferencias, Doze y force-stop.
- **Ledger y preferencias:** antes de eliminar el almacén ntfy, la migración de la aplicación copia y confirma el ledger legacy de private_ntfy_notifications a private_notification_event_ledger. Después puede retirar URL, tópico, cursor y token ntfy y borrar la clave Android Keystore asociada. No debe vaciarse la preferencia legacy antes de confirmar el ledger. Las preferencias por instancia/evento, historial y canales permanecen en sus stores actuales.
- **Permisos y presentación:** conservar POST_NOTIFICATIONS, NotificationPermissionHandler, AndroidNotificationEventProcessor y sus canales estables. El handler FCM existente debe seguir validando el sobre, resolviendo instancia, aplicando preferencias y deduplicando antes de presentar.
- **WorkManager:** conservar la dependencia porque FcmInstallationWorker y FcmNotificationEventWorker usan WorkManager. Solo se elimina la integración específica del sondeo ntfy.
- **Relay:** después de la puerta, eliminar la selección y configuración ntfy y dejar FCM como única salida del outbox. Mantener normalización, autenticación Basic, persistencia, rutas de webhook de Radarr/Sonarr, registro/revocación de instalaciones y salud del relay.
- **Red de despliegue:** conectar webhookRelay directamente a integration, sin `network_mode` acoplado al contenedor ntfy. Caddy reenvía health, webhooks y /fcm/installations al relay. Se conserva `internal: true` y se añade un proxy Squid separado en integration y fcm-egress. El relay usa las propiedades proxy de Java; Squid solo permite CONNECT 443 a `fcm.googleapis.com` y `oauth2.googleapis.com`, y rechaza lo demás y direcciones privadas. Compose no configura el firewall del host: el operador debe impedir la salida directa de webhookRelay, habilitar DNS y HTTPS solo desde el proxy y comprobar la política real antes del despliegue. El smoke test local valida la entrada, no la publicación ni la entrega FCM. Los puertos de loopback y Tailscale Serve se conservan para la entrada privada.
- **Rollback y limpieza:** documentar antes de desactivar ntfy los checks de salud FCM/webhook, los pasos para restaurar la app y el relay, y qué versiones instaladas aún dependen de ntfy. Mantener servicio, copia protegida de configuración y credenciales durante la ventana de rollback acordada. Tras cerrar esa ventana, retirar tokens, hashes, ACL, tópico, secretos y volúmenes solo de ntfy desde el gestor o host donde residan; no buscar valores secretos en el repositorio ni copiarlos a la documentación.

## Inventory

| Área | Punto actual | Acción posterior a AR-29 | Conservación requerida |
| --- | --- | --- | --- |
| Interfaz Android | IntegrationsSettingsScreen y NtfyNotificationSettingsCard | Quitar tarjeta y accesos de configuración ntfy | FcmInstallationSettingsCard y ajustes por instancia |
| Arranque Android | ArrMateyApplication y MainActivity | Quitar programación y cancelación del sondeo ntfy | Inicialización y recepción FCM |
| Cliente Android | NtfyNotificationClient, NtfyNotificationWorker, NtfyNotificationWorkScheduler, NtfyNotificationConfigStore y NtfyNotificationEventParser | Retirar polling, cursor, configuración y parser ntfy tras implementar la migración del ledger | FcmInstallationClient, FcmInstallationWorker, FcmNotificationEventWorker, parser FCM y procesador local |
| Estado Android | NotificationEventLedgerStore, preferencias privadas y backup_rules.xml | Copiar y confirmar primero el ledger legacy; luego limpiar los campos ntfy y la clave Keystore | Ledger duradero, preferencias por instancia/evento, historial, permisos y canales |
| Recursos y pruebas Android | strings base/es, pruebas del parser y ledger | Eliminar texto y pruebas específicas ntfy; añadir pruebas de migración y retención/deduplicación | Recursos y pruebas de FCM y del procesador compartido |
| Relay | WebhookEvent, Main, NtfyPublisher, NtfyPublisherTest y RelayConfigTest | Quitar enum/configuración y publicador ntfy; exigir FCM para publicación | Normalizador, autenticación, SQLite, outbox, FcmEventPublisher y store de instalaciones |
| Compose y proxy | webhookRelay/deploy/compose.yaml y Caddyfile | Quitar servicio, dependencia de namespace, variables NTFY, ACL, volúmenes y proxy catch-all a ntfy | webhookRelay, health, rutas Radarr/Sonarr y /fcm/installations |
| Smoke test y CI | deploy/scripts/smoke-test.sh y create-ci-env.sh | Quitar generación y comprobaciones ntfy; mantener comprobaciones webhook/health sin requerir Firebase real | Pruebas de autenticación y procesamiento del relay |
| Operación | webhookRelay/deploy/README.md y webhookRelay/README.md | Actualizar arquitectura, salud, rollback y limpieza | Procedimientos reproducibles sin credenciales activas en Git |
| Secretos externos | .env ignorado, gestor de secretos y host privado | Inventariar ubicaciones con el operador y retirar solo después de aceptación y fin de rollback | Credenciales FCM, datos SQLite del relay y secretos de otros servicios |

El proxy de salida no sustituye la configuración del firewall del homelab. No se considera validada la egress de producción hasta que el operador confirme que webhookRelay no puede salir directamente, que Squid acepta solo los endpoints FCM/OAuth indicados y que el host no concede una salida más amplia a otros contenedores.

## Risks / Trade-offs

- [Riesgo] La aceptación del backend se confunde con recepción en el teléfono → exigir evidencia desde ambos extremos y bloquear la retirada hasta completar la matriz AR-29.
- [Riesgo] La limpieza de preferencias borra historial de deduplicación → confirmar y probar la migración del ledger antes de limpiar la preferencia antigua.
- [Riesgo] Dispositivos con una versión anterior siguen necesitando ntfy → registrar la política de versiones y mantener servicio/credenciales durante la ventana de rollback.
- [Riesgo] La topología actual acopla el relay al namespace de ntfy → mover el relay a la red privada y verificar el proxy de todas las rutas conservadas antes de apagar el servicio.
- [Riesgo] La red Compose internal impide que el relay alcance FCM/OAuth → mantener ese límite en este cambio y exigir que el operador apruebe una política de salida antes de considerar validada esa topología.
- [Riesgo] Retirar WorkManager rompe la entrega FCM → mantener la dependencia mientras haya cualquier worker FCM.

## Migration Plan

1. Aceptación de AR-29 registrada como «Listo» el 28-12-2026 en el comentario 10077.
2. Retirar el transporte ntfy del producto y del despliegue con pruebas de migración del ledger, preferencias, canales, permiso, webhooks y publicación FCM. Mantener webhookRelay.
3. Antes del corte operativo, publicar el procedimiento de salud, rollback de app/relay y política para versiones instaladas; revisar con el operador qué secretos y volúmenes ntfy existen fuera del repositorio.
4. Desplegar y comprobar FCM y webhooks con la aceptación aprobada. Deshabilitar el servicio privado solo con rollback documentado; limpiar secretos y datos exclusivos ntfy al terminar la ventana acordada.
5. Ejecutar validaciones del repositorio y abrir una PR hacia custom. Dejar el cambio sin archivar mientras quede una intervención externa, revisión o limpieza pendiente.

## Open Questions

- Antes de apagar ntfy, confirmar qué versiones instaladas de ArrMatey siguen siendo compatibles con la ruta antigua y fijar una ventana de rollback con el operador.
- Definir con el operador la salida HTTPS de webhookRelay hacia FCM/OAuth sin ampliar por defecto el aislamiento de Compose.
