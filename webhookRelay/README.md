# Receptor de webhooks

`webhookRelay` es un servicio JVM que recibe notificaciones Connect de Radarr 7.x y Sonarr 4.x, guarda un evento reducido en SQLite y lo entrega al transporte configurado (`ntfy` o FCM HTTP v1) desde una cola reintentable.

## Configuración

El runtime lee la configuración del entorno. `WEBHOOK_INSTANCES` y las credenciales de cada instancia son obligatorias. `NOTIFICATION_TRANSPORT` elige `ntfy` (valor predeterminado) o `fcm`; cada transporte requiere sus propias variables. El registro seguro de instalaciones y el publicador FCM comparten el SQLite del outbox.

| Variable | Obligatoria | Valor / formato |
| --- | --- | --- |
| `WEBHOOK_INSTANCES` | Sí | Lista separada por comas de `radarr:<id>` y/o `sonarr:<id>`, por ejemplo `radarr:main,sonarr:main`. |
| `WEBHOOK_<FUENTE>_<ID>_USERNAME` | Sí, por instancia | Usuario Basic Auth. `<FUENTE>` y `<ID>` se convierten a mayúsculas y todo carácter que no sea letra o número se sustituye por `_`. |
| `WEBHOOK_<FUENTE>_<ID>_PASSWORD` | Sí, por instancia | Contraseña Basic Auth independiente por instancia. |
| `NOTIFICATION_TRANSPORT` | No | `ntfy` (predeterminado) o `fcm`. Cambiar a `ntfy` permite rollback sin borrar instalaciones. |
| `NTFY_BASE_URL` | Cuando `ntfy` está activo | URL base de ntfy; se exige HTTPS salvo cuando el host es loopback. |
| `NTFY_TOPIC` | Cuando `ntfy` está activo | Tópico ntfy con letras, números, `_` o `-`. |
| `NTFY_TOKEN` | Cuando `ntfy` está activo | Token Bearer para ntfy. |
| `FCM_PROJECT_ID` | Cuando `fcm` está activo | ID del proyecto destino de Firebase. |
| `GOOGLE_APPLICATION_CREDENTIALS` | Cuando `fcm` está activo | Ruta absoluta al JSON de cuenta de servicio montado como secreto dentro del servidor. El contenido no se pasa por variables de entorno. |
| `WEBHOOK_DATABASE_PATH` | No | Archivo SQLite; por defecto `data/webhook-events.sqlite`. |
| `WEBHOOK_BIND_HOST` | No | Dirección de escucha; por defecto `127.0.0.1`. |
| `WEBHOOK_PORT` | No | Puerto entre 1 y 65535; por defecto `8080`. |
| `WEBHOOK_EVENT_RETENTION_DAYS` | No | Días que se conservan los eventos entregados; por defecto `30`, rango `1..3650`. |
| `FCM_INSTALLATION_ENROLLMENT_KEY` | Cuando `fcm` está activo | Clave aleatoria de 32 bytes en base64url para permitir altas FCM del propietario del relay. |
| `FCM_TOKEN_ENCRYPTION_KEY` | Cuando `fcm` está activo | Clave aleatoria AES de 32 bytes codificada en Base64 para cifrar tokens FCM en SQLite. |

Por ejemplo, `radarr:main` usa `WEBHOOK_RADARR_MAIN_USERNAME` y `WEBHOOK_RADARR_MAIN_PASSWORD`. Para `sonarr:archive-1`, usa `WEBHOOK_SONARR_ARCHIVE_1_USERNAME` y `WEBHOOK_SONARR_ARCHIVE_1_PASSWORD`.

No guardes estas variables en Git ni en fixtures. Inyéctalas desde el gestor de secretos o el entorno del proceso. Conserva el bind de loopback y publica el receptor solo por LAN/Tailscale o mediante un proxy que termine TLS. Basic Auth no cifra la conexión.

## Registro de instalaciones FCM

La función de alta está desactivada si no se configuran las dos variables `FCM_*`. Si solo se configura una, el relay no arranca. Genera ambas con un generador criptográfico para obtener 32 bytes y guárdalas en un gestor de secretos o en el `.env` local ignorado por Git. Conserva una copia protegida de `FCM_TOKEN_ENCRYPTION_KEY` separada de SQLite, ya que perderla impide descifrar los tokens.

El relay representa a un propietario. `POST /fcm/installations` acepta `Authorization: Bearer <FCM_INSTALLATION_ENROLLMENT_KEY>` y un JSON con `installationId`, `managementCredential` y `token`. ArrMatey genera y cifra el ID aleatorio y la credencial antes de enviar el primer alta. El relay guarda solo el hash de la credencial; un reintento con el mismo ID/credencial reemplaza el token de esa instalación en vez de crear un duplicado. Una credencial incorrecta no puede tomar el ID de otro dispositivo. `PUT /fcm/installations/{installationId}` renueva el token con la credencial individual; `DELETE /fcm/installations/{installationId}` revoca el destino.

La primera alta devuelve `201` sin cuerpo; un alta idempotente repetida, una rotación y una revocación aceptadas devuelven `204`. JSON malformado devuelve `400`, contenido distinto de JSON `415`, cuerpo superior a 8 KiB `413`, falta de autorización o credencial no válida `401`, y FCM desactivado o SQLite no disponible `503`. No hay respuesta que incluya el token ni la credencial individual.

Las respuestas no ofrecen búsqueda, listado ni lectura de tokens. El relay cifra los tokens en SQLite con AES-256-GCM y solo los descifra desde su API interna de destinos activos para el publicador FCM. La credencial de gestión se guarda como SHA-256. Los endpoints requieren HTTPS fuera de loopback; Caddy enruta `/fcm/installations` al relay. La revocación desde ArrMatey elimina el token activo. Si una persona va a desinstalar la app, debe desconectarla primero desde sus ajustes, ya que Android no notifica la desinstalación al relay.

La clave de inscripción autoriza altas nuevas en ese relay; no sustituye la credencial individual ni permite consultar instalaciones existentes. Para rotarla, sustituye el valor del gestor de secretos y reinicia el relay; las instalaciones ya registradas continúan renovando y revocando con sus credenciales individuales. Entrega la clave nueva solo a dispositivos autorizados que aún deban completar el alta.

No sustituyas directamente `FCM_TOKEN_ENCRYPTION_KEY`: la versión actual no re cifra la base de datos al arrancar y los tokens existentes dejarían de poder leerse. Mantén una copia de la clave fuera del volumen SQLite. Su rotación requiere una migración de mantenimiento que lea los tokens con la clave anterior y los vuelva a guardar con la nueva; esa migración aún no está implementada.

## Ejecución local

Con JDK 21 y las variables anteriores configuradas:

```bash
./gradlew :webhookRelay:run
```

Comprueba `GET /health/live`. Configura en cada instancia de Radarr/Sonarr un webhook Connect hacia `POST /webhooks/{source}/{instanceId}`, con tipo de contenido JSON y el usuario/contraseña asignados a esa instancia. Por ejemplo, la instancia `main` de Radarr apunta a `/webhooks/radarr/main`. El webhook `Test` recibe `200` y no crea un evento multimedia.

Un evento nuevo devuelve `202` con su `eventId`; un duplicado devuelve `200`. Se puede consultar la entrega con `GET /webhooks/{source}/{instanceId}/events/{eventId}` usando Basic Auth de esa instancia. El estado incluye `pending`, `accepted_by_transport` o `failed_final` y el número de intentos, sin devolver el contenido del evento. `accepted_by_transport` no confirma que FCM haya entregado o mostrado el aviso en un dispositivo.

## Normalización y entrega

- `Grab` genera `GRABBED`. El webhook `Download` de Arr representa la importación: `isUpgrade=false` o ausente genera `IMPORTED`, y `isUpgrade=true` genera `UPGRADED`.
- Se aceptan `HealthIssue`, `HealthRestored` y `ManualInteractionRequired`. `DownloadFailed`, `ImportFailed` y sus aliases se normalizan si llegan desde una integración configurada; no se consideran triggers nativos garantizados de Connect.
- `DOWNLOAD_COMPLETED` y `PLEX_INDEXED` son tipos distintos del modelo, pero este servicio no los emite: no consulta qBittorrent ni Plex. Una importación no demuestra que la descarga haya terminado ni que Plex haya indexado el medio.
- Solo se guarda el evento normalizado. El JSON original, secretos, rutas locales y mensajes libres no se guardan ni se incluyen en las respuestas. Los eventos `accepted_by_transport` se purgan de SQLite cada hora cuando superan `WEBHOOK_EVENT_RETENTION_DAYS` (30 días por defecto). Los eventos pendientes y `failed_final` se conservan para reintento o diagnóstico.
- Cada publicación ntfy conserva el `eventId` estable, la fuente (`radarr`/`sonarr`), el `instanceId` de la ruta webhook y el tipo normalizado en la cabecera `Click`. Cuando el webhook aporta esos datos, la URI añade `mediaId`, `fileId`, `year`, `downloadId` y `downloadClient`; cada parámetro adicional es opcional para que la app siga aceptando enlaces emitidos por versiones anteriores del relay. El cuerpo visible mantiene solo el título multimedia o `Evento multimedia recibido`; ntfy puede asignar un ID de mensaje distinto si el outbox repite una publicación.
- La entrega a ntfy usa backoff exponencial desde un segundo, limitado a 15 minutos y diez intentos. Tras diez fallos queda en `failed_final` para inspección local. La entrega es al menos una vez: una caída después de publicar y antes de marcar como entregado puede repetir el aviso; `eventId` permite reconocerlo.

## Transporte FCM HTTP v1

El contrato data-only usa `arrmatey.event.v1` con los campos `schema`, `source`, `instanceId`, `eventId`, `type` y `title` opcional. Cada reintento conserva el mismo `eventId`, para que ArrMatey deduplique por `source + instanceId + eventId` aunque FCM haya aceptado una solicitud cuya respuesta se perdió. No se envía un bloque `notification`: el servicio Android valida el sobre, usa las preferencias de esa instancia y crea una notificación local con la misma clave estable que ntfy.

El JSON HTTP v1 establece prioridad Android `NORMAL` y TTL `86400s` (24 horas). La prioridad normal puede retrasar mensajes durante Doze y FCM puede descartarlos al vencer el TTL. Una respuesta 2xx solo significa que FCM aceptó la solicitud; no existe en este flujo un acuse de recepción, presentación ni lectura del dispositivo.

Para habilitar el runtime, configura `NOTIFICATION_TRANSPORT=fcm`, `FCM_PROJECT_ID`, `FCM_INSTALLATION_ENROLLMENT_KEY` y `FCM_TOKEN_ENCRYPTION_KEY`. Monta el JSON de cuenta de servicio fuera del contexto de build en una ruta protegida; Compose lo expone como `/run/secrets/fcm-service-account.json` y `GOOGLE_APPLICATION_CREDENTIALS` apunta a esa ruta. El fichero de host debe ser legible por el UID 10001 del contenedor y limitar su lectura al servicio. Concede a la cuenta el permiso Firebase Cloud Messaging necesario. El token OAuth corto se obtiene con el scope `https://www.googleapis.com/auth/firebase.messaging`. No pongas el JSON en Git, `.env`, fixtures, logs, argumentos de proceso, recursos Android ni imágenes. `.gitignore` y `.dockerignore` excluyen archivos de cuenta de servicio y credenciales FCM.

Las pruebas automatizadas usan un servidor HTTP local y un proveedor de token falso; no requieren una cuenta Firebase, token de instalación ni secreto real. La prueba física debe usar un proyecto Firebase de prueba y una instalación autorizada por el flujo de ArrMatey. No se debe copiar un token FCM a una variable del servidor para sustituir el registro de instalaciones.

El outbox reintenta errores de red, cuota e indisponibilidad de forma acotada; para cuota respeta el mínimo de un minuto y `Retry-After`. Un `UNREGISTERED` o un `INVALID_ARGUMENT` específico de FCM para un mensaje válido borra el token activo solo si sigue siendo el token enviado y reporta el ID de instalación. Un error genérico de payload no invalida tokens. La rotación puede registrar un token nuevo después de la invalidación. Si una entrega a un destino falla transitoriamente después de que otro la aceptó, se repite el evento con el mismo `eventId` y el cliente lo deduplica. Tras el máximo de intentos el evento queda `failed_final`; FCM no ofrece garantía exactly-once ni confirma entrega al dispositivo.

Para rollback, cambia `NOTIFICATION_TRANSPORT` a `ntfy` y reinicia el relay. Los eventos ya aceptados por FCM permanecen `accepted_by_transport`; solo se procesan los que sigan pendientes. Conserva el JSON de servicio y las claves de instalación bajo gestión protegida y no las copies a la imagen.

Los fixtures de Radarr 7.0.3.10918 y Sonarr 4.0.20.3014 están en `src/test/resources/fixtures/`. Revisa compatibilidad antes de habilitar una major de Arr distinta.
