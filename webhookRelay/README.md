# Receptor de webhooks

webhookRelay recibe eventos Connect de Radarr 7.x y Sonarr 4.x, guarda un evento normalizado en SQLite y lo entrega a instalaciones activas mediante FCM HTTP v1 desde una cola reintentable. FCM es el único transporte de salida.

## Configuración

El runtime exige credenciales por cada instancia declarada en WEBHOOK_INSTANCES y una configuración completa de FCM.

| Variable | Obligatoria | Valor o formato |
| --- | --- | --- |
| WEBHOOK_INSTANCES | Sí | Lista separada por comas de radarr:<id> y/o sonarr:<id>, por ejemplo radarr:main,sonarr:main. |
| WEBHOOK_<FUENTE>_<ID>_USERNAME | Sí, por instancia | Usuario Basic Auth. La fuente y el ID se convierten a mayúsculas; otros caracteres se sustituyen por _. |
| WEBHOOK_<FUENTE>_<ID>_PASSWORD | Sí, por instancia | Contraseña Basic Auth independiente por instancia. |
| FCM_PROJECT_ID | Sí | ID del proyecto destino de Firebase. |
| GOOGLE_APPLICATION_CREDENTIALS | Sí | Ruta absoluta al JSON de cuenta de servicio montado como secreto dentro del servidor. |
| FCM_INSTALLATION_ENROLLMENT_KEY | Sí | Clave aleatoria de 32 bytes codificada en base64url. |
| FCM_TOKEN_ENCRYPTION_KEY | Sí | Clave AES aleatoria de 32 bytes codificada en Base64 para cifrar tokens en SQLite. |
| WEBHOOK_DATABASE_PATH | No | Archivo SQLite; por defecto data/webhook-events.sqlite. |
| WEBHOOK_BIND_HOST | No | Dirección de escucha; por defecto 127.0.0.1. |
| WEBHOOK_PORT | No | Puerto entre 1 y 65535; por defecto 8080. |
| WEBHOOK_EVENT_RETENTION_DAYS | No | Retención de eventos aceptados; por defecto 30 días, rango 1..3650. |

No guardes variables ni archivos de servicio en Git, fixtures, imágenes, APK, logs o argumentos de proceso. Monta el JSON desde un gestor de secretos o una ruta protegida fuera del contexto de build. Basic Auth no cifra la conexión: publica el relay solo detrás de TLS y limita la entrada a la red privada aprobada.

El relay necesita salida HTTPS hacia FCM y OAuth de Google para publicar avisos. No expone un puerto del host; Caddy publica únicamente su proxy de entrada en loopback. La pila de smoke test conserva una red Compose interna y comprueba la entrada de webhooks, no la salida a FCM ni la entrega a un teléfono.

## Registro de instalaciones FCM

El relay representa a un propietario. POST /fcm/installations acepta Authorization: Bearer <FCM_INSTALLATION_ENROLLMENT_KEY> y un JSON con installationId, managementCredential y token. ArrMatey protege sus credenciales locales con Android Keystore. El relay cifra los tokens en SQLite con AES-256-GCM y guarda el hash de las credenciales de gestión.

PUT /fcm/installations/{installationId} renueva el token con su credencial individual. DELETE /fcm/installations/{installationId} revoca el destino. Un alta nueva devuelve 201 sin cuerpo; las operaciones idempotentes aceptadas devuelven 204. Las respuestas no incluyen tokens ni credenciales.

No sustituyas FCM_TOKEN_ENCRYPTION_KEY directamente: no existe migración automática de la base SQLite al arrancar. Mantén una copia protegida separada del volumen. Para rotarla hace falta volver a cifrar los tokens con la clave anterior y la nueva.

## Ejecución local

Con JDK 21 y todas las variables anteriores configuradas:

    ./gradlew :webhookRelay:run

Comprueba GET /health/live. Configura cada instancia Radarr/Sonarr para llamar a POST /webhooks/{source}/{instanceId} con JSON y las credenciales Basic asignadas. El webhook Test devuelve 200 y no crea un evento multimedia.

Un evento nuevo devuelve 202 con eventId; un duplicado devuelve 200. Se puede consultar el estado con GET /webhooks/{source}/{instanceId}/events/{eventId}. accepted_by_transport solo significa que FCM aceptó una solicitud, no que un dispositivo la recibiera o mostrara.

## Normalización y entrega

- Grab genera GRABBED. Download genera IMPORTED o UPGRADED según isUpgrade.
- Se aceptan HealthIssue, HealthRestored y ManualInteractionRequired. DownloadFailed, ImportFailed y aliases se normalizan si llegan desde una integración configurada; no se consideran triggers nativos garantizados de Connect.
- DOWNLOAD_COMPLETED y PLEX_INDEXED existen en el modelo, pero el relay no los emite: no consulta qBittorrent ni Plex. Una importación no demuestra fin de descarga ni indexación.
- Solo se guarda el evento normalizado. El JSON original, secretos, rutas locales y mensajes libres no se guardan ni se incluyen en respuestas. Los eventos accepted_by_transport se purgan cada hora al superar WEBHOOK_EVENT_RETENTION_DAYS. Los eventos pendientes y failed_final se conservan para reintento o diagnóstico.
- FCM recibe arrmatey.event.v1 data-only con schema, source, instanceId, eventId, type y title opcional; usa prioridad Android NORMAL y TTL de 86400 segundos. No se envía message.notification. Android aplica preferencias y deduplicación local antes de crear avisos.
- El outbox reintenta errores de red, cuota e indisponibilidad de forma acotada. Para cuota respeta el mínimo de un minuto y Retry-After. UNREGISTERED o un INVALID_ARGUMENT específico de FCM invalida el destino por installationId si el token sigue siendo el mismo. Un error genérico de payload no invalida tokens.
- El envío es al menos una vez. Un reintento conserva eventId; Android deduplica por source + instanceId + eventId. FCM no ofrece garantía exactly-once ni un acuse de recepción del dispositivo.

Las pruebas automatizadas usan HTTP local y un proveedor de token falso; no requieren una cuenta Firebase real. Para recepción física se necesita una versión instalable, una instalación FCM autorizada y eventos de prueba desde Radarr y Sonarr.
