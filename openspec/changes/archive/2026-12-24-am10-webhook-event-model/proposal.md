# Proposal

## Why

ArrMatey no tiene un receptor persistente para los avisos Connect de Radarr y Sonarr, así que todavía no puede convertirlos en eventos seguros y deduplicados para el flujo de notificaciones. Esta capacidad debe fijar el contrato con las versiones verificadas de AM-09 y conservar la diferencia entre seleccionar una descarga, importarla y comprobarla después en Plex.

## What Changes

- Añadir un servicio JVM desplegable que reciba webhooks autenticados por instancia y acepte los formatos observados en Radarr 7.0.3.10918 y Sonarr 4.0.20.3014.
- Normalizar Grab, Import, Upgrade, incidencias, interacción manual y fallos reconocidos, guardando un evento y una entrega pendiente de forma duradera e idempotente.
- Reintentar la publicación de eventos persistidos hacia ntfy con backoff acotado y sin registrar ni conservar el payload original o las credenciales.
- Incluir fixtures versionadas por servicio y pruebas de autenticación, validación, duplicados, correlación y reintentos.
- Mantener `DownloadCompleted`, `Imported` y `PlexIndexed` como etapas distintas. Los webhooks *arr solo acreditan Grab e importación; la integración con qBittorrent/Plex queda pendiente de credenciales, despliegue y verificación de esas APIs.

## Capabilities

### New Capabilities

- `webhook-events`: recepción autenticada, normalización por servicio y versión, persistencia idempotente y entrega reintentable de eventos multimedia.

### Modified Capabilities

Ninguna.

## Impact

- Nuevo módulo `webhookRelay` para el servicio y sus pruebas, incluido en Gradle y Spotless.
- Dependencias JVM de Ktor Server, SQLite JDBC y cliente HTTP de ntfy.
- Variables de entorno para instancias, credenciales, base SQLite y destino ntfy; guía de ejecución y límites de la integración.
- No se cambia el cliente móvil, no se conecta a instalaciones reales ni se incluyen secretos o payloads en el repositorio.
