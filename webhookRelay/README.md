# Receptor de webhooks

`webhookRelay` es un servicio JVM que recibe notificaciones Connect de Radarr 7.x y Sonarr 4.x, guarda un evento reducido en SQLite y lo entrega a ntfy desde una cola reintentable.

## Configuración

El servicio lee la configuración del entorno. `WEBHOOK_INSTANCES` y las credenciales de cada instancia, además de las tres variables de ntfy, son obligatorias.

| Variable | Obligatoria | Valor / formato |
| --- | --- | --- |
| `WEBHOOK_INSTANCES` | Sí | Lista separada por comas de `radarr:<id>` y/o `sonarr:<id>`, por ejemplo `radarr:main,sonarr:main`. |
| `WEBHOOK_<FUENTE>_<ID>_USERNAME` | Sí, por instancia | Usuario Basic Auth. `<FUENTE>` y `<ID>` se convierten a mayúsculas y todo carácter que no sea letra o número se sustituye por `_`. |
| `WEBHOOK_<FUENTE>_<ID>_PASSWORD` | Sí, por instancia | Contraseña Basic Auth independiente por instancia. |
| `NTFY_BASE_URL` | Sí | URL base de ntfy; se exige HTTPS salvo cuando el host es loopback. |
| `NTFY_TOPIC` | Sí | Tópico ntfy con letras, números, `_` o `-`. |
| `NTFY_TOKEN` | Sí | Token Bearer para ntfy. |
| `WEBHOOK_DATABASE_PATH` | No | Archivo SQLite; por defecto `data/webhook-events.sqlite`. |
| `WEBHOOK_BIND_HOST` | No | Dirección de escucha; por defecto `127.0.0.1`. |
| `WEBHOOK_PORT` | No | Puerto entre 1 y 65535; por defecto `8080`. |
| `WEBHOOK_EVENT_RETENTION_DAYS` | No | Días que se conservan los eventos entregados; por defecto `30`, rango `1..3650`. |

Por ejemplo, `radarr:main` usa `WEBHOOK_RADARR_MAIN_USERNAME` y `WEBHOOK_RADARR_MAIN_PASSWORD`. Para `sonarr:archive-1`, usa `WEBHOOK_SONARR_ARCHIVE_1_USERNAME` y `WEBHOOK_SONARR_ARCHIVE_1_PASSWORD`.

No guardes estas variables en Git ni en fixtures. Inyéctalas desde el gestor de secretos o el entorno del proceso. Conserva el bind de loopback y publica el receptor solo por LAN/Tailscale o mediante un proxy que termine TLS. Basic Auth no cifra la conexión.

## Ejecución local

Con JDK 21 y las variables anteriores configuradas:

```bash
./gradlew :webhookRelay:run
```

Comprueba `GET /health/live`. Configura en cada instancia de Radarr/Sonarr un webhook Connect hacia `POST /webhooks/{source}/{instanceId}`, con tipo de contenido JSON y el usuario/contraseña asignados a esa instancia. Por ejemplo, la instancia `main` de Radarr apunta a `/webhooks/radarr/main`. El webhook `Test` recibe `200` y no crea un evento multimedia.

Un evento nuevo devuelve `202` con su `eventId`; un duplicado devuelve `200`. Se puede consultar la entrega con `GET /webhooks/{source}/{instanceId}/events/{eventId}` usando Basic Auth de esa instancia. El estado incluye `pending`, `delivered` o `failed_final` y el número de intentos, sin devolver el contenido del evento.

## Normalización y entrega

- `Grab` genera `GRABBED`. El webhook `Download` de Arr representa la importación: `isUpgrade=false` o ausente genera `IMPORTED`, y `isUpgrade=true` genera `UPGRADED`.
- Se aceptan `HealthIssue`, `HealthRestored` y `ManualInteractionRequired`. `DownloadFailed`, `ImportFailed` y sus aliases se normalizan si llegan desde una integración configurada; no se consideran triggers nativos garantizados de Connect.
- `DOWNLOAD_COMPLETED` y `PLEX_INDEXED` son tipos distintos del modelo, pero este servicio no los emite: no consulta qBittorrent ni Plex. Una importación no demuestra que la descarga haya terminado ni que Plex haya indexado el medio.
- Solo se guarda el evento normalizado. El JSON original, secretos, rutas locales y mensajes libres no se guardan ni se incluyen en las respuestas. Los eventos entregados se purgan de SQLite cada hora cuando superan `WEBHOOK_EVENT_RETENTION_DAYS` (30 días por defecto). Los eventos pendientes y `failed_final` se conservan para reintento o diagnóstico.
- Cada publicación ntfy conserva el `eventId` estable, la fuente (`radarr`/`sonarr`), el `instanceId` de la ruta webhook y el tipo normalizado en la cabecera `Click`. Cuando el webhook aporta esos datos, la URI añade `mediaId`, `fileId`, `year`, `downloadId` y `downloadClient`; cada parámetro adicional es opcional para que la app siga aceptando enlaces emitidos por versiones anteriores del relay. El cuerpo visible mantiene solo el título multimedia o `Evento multimedia recibido`; ntfy puede asignar un ID de mensaje distinto si el outbox repite una publicación.
- La entrega a ntfy usa backoff exponencial desde un segundo, limitado a 15 minutos y diez intentos. Tras diez fallos queda en `failed_final` para inspección local. La entrega es al menos una vez: una caída después de publicar y antes de marcar como entregado puede repetir el aviso; `eventId` permite reconocerlo.

Los fixtures de Radarr 7.0.3.10918 y Sonarr 4.0.20.3014 están en `src/test/resources/fixtures/`. Revisa compatibilidad antes de habilitar una major de Arr distinta.
