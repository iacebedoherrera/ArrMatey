# Design

## Context

El proyecto actual es una app Kotlin Multiplatform y sus módulos `shared` y `networking` no exponen un endpoint estable de entrada en la red del homelab. AM-09 documenta Radarr 7.0.3.10918, Sonarr 4.0.20.3014 y qBittorrent 5.2.3. Los webhooks Connect aportan eventos `Grab` e importación; Radarr y Sonarr usan `Download` para la importación, con `isUpgrade` para distinguir mejoras. La especificación de producto y los límites funcionales están en `openspec/changes/am10-webhook-event-model/specs/webhook-events/spec.md`.

## Goals / Non-Goals

**Goals:**

- Ejecutar el receptor en una máquina accesible por las instancias *arr sin depender de que ArrMatey esté abierta en el móvil.
- Confirmar cada evento solo después de persistirlo y de su entrada en la cola de entrega.
- Aislar credenciales y correlaciones por instancia y mantener una entrega reintentable.

**Non-Goals:**

- Consultar APIs de qBittorrent o Plex, ni afirmar que el cliente terminó o que Plex indexó un archivo sin una señal independiente.
- Configurar automáticamente Connect, abrir puertos públicos o gestionar TLS/reverse proxy del homelab.
- Conservar el JSON original, rutas del sistema de archivos o mensajes de error libres.

## Decisions

### Servicio JVM independiente

Añadir `webhookRelay` como aplicación Kotlin/JVM con Ktor Server Netty. El servidor corre en el host del homelab, mientras `shared` sigue siendo código móvil KMP. Un endpoint dentro de Android no es fiable para tráfico entrante cuando la app está parada o el teléfono cambia de red. Se consideró ampliar `shared`, pero sus targets y ciclo de vida móvil no proporcionan un proceso servidor apropiado.

### Ruta e identidad de instancia

Usar `POST /webhooks/{source}/{instanceId}`; la ruta selecciona una configuración explícita de origen y credenciales. Sonarr y Radarr configurarán Basic Auth con usuario/contraseña diferentes por instancia. La comparación se hará sobre los bytes completos del valor esperado con una comparación de tiempo constante. El servicio se expondrá solo en LAN/Tailscale o tras un proxy con TLS; no escuchará en una dirección pública por defecto.

Rechazar contenido no JSON, payloads mayores de 256 KiB, JSON inválido y objetos sin `eventType`. Las respuestas de error serán genéricas, no repetirán campos enviados y no se instalará middleware que registre encabezados o cuerpos.

### Perfiles de normalización

Derivar origen de la ruta y versión de `applicationVersion`, con fallback a `User-Agent`. Mantener fixtures separados para Radarr 7.0.3.10918 y Sonarr 4.0.20.3014. Admitir campos adicionales; si se recibe una major no soportada, rechazarla antes de guardar. Normalizar `Grab`, `Download` con `isUpgrade`, incidencias y aliases de fallo. Tratar `Test` como acuse de conectividad sin evento multimedia.

`Download` produce `Imported`, salvo `isUpgrade=true`, que produce `Upgraded`. Los triggers nativos documentados incluyen importación, upgrade, Health Issue/Restored y Manual Interaction Required. `DownloadFailed` e `ImportFailed` se aceptan como aliases de fallo si una instancia los envía, pero no se presuponen como triggers nativos habilitados. No se crea una etapa `DownloadCompleted` ni `PlexIndexed` a partir de `Download`. El modelo reserva ambas etapas para una integración independiente; el sondeo de qBittorrent y la comprobación Plex quedan excluidos hasta contar con configuración segura y una ruta de correlación verificable. Véanse [Radarr Connect](https://wiki.servarr.com/radarr/settings#connect) y [Sonarr Connect](https://wiki.servarr.com/sonarr/settings#connect).

### Identidad y minimización de datos

Crear el ID idempotente mediante SHA-256 de origen, clave de instancia, tipo, fecha y campos estables de correlación (`downloadId`, media ID, ID de archivo e indicador de upgrade). Si faltan campos temporales e identificadores, añadir un hash de la representación JSON canonicalizada. Calcular `correlationId` con origen, instancia y `downloadId` (o media ID alternativo), sin almacenar el identificador original.

Persistir solo tipo normalizado, origen/instancia, versión, hora, título, IDs internos de media/archivo, calidad, cliente de descarga y hashes. Omitir JSON sin procesar, URL de aplicación, ruta, nombres de usuario, secretos y texto libre de salud/fallo. El evento de salida a ntfy usa exclusivamente ese modelo reducido.

### SQLite y outbox

Guardar evento y estado de entrega en una tabla SQLite con `eventId` como clave primaria. Insertar en una transacción; la restricción única hace atómica la deduplicación. Los eventos nuevos se confirman con 202 y los duplicados con 200. Un worker recupera filas pendientes y publica en ntfy; el resultado exitoso marca la entrega como completa.

Los errores temporales programan backoff exponencial desde un segundo, con tope de 15 minutos y diez intentos. El error final conserva el evento en estado fallido para inspección, pero no conserva el mensaje o respuesta del transporte. La entrega es al menos una vez: un proceso que caiga después de publicar y antes de marcar como completado podría repetir el aviso; el `eventId` permite deduplicarlo aguas abajo.

### Adaptador ntfy

Usar una interfaz de publicación inyectable y un adaptador HTTP pequeño sin logging de solicitudes. La URL, tópico y token se leen del entorno, nunca de fixtures ni de la base de datos. Las pruebas sustituyen el adaptador y verifican persistencia/reintento sin conectarse a un ntfy real.

## Risks / Trade-offs

- [Un cambio de payload dentro de una major] → Fixtures por versión conocida, tolerancia a campos extra y rechazo visible de majors nuevas hasta revisar su compatibilidad.
- [Credenciales Basic Auth sin TLS] → Limitar el servicio a red privada o exigir terminación TLS en un proxy antes de publicar webhooks fuera del host.
- [Entrega duplicada a ntfy tras una caída en la ventana de confirmación] → Entrega al menos una vez y `eventId` estable para deduplicación posterior.
- [Un evento de error puede traer rutas o texto sensible] → Guardar solo la clase de error y campos de media seleccionados; responder y registrar sin cuerpo.
- [No hay evidencia de fin del cliente o indexación Plex] → Mantener etapas distintas y no inferirlas; qBittorrent/Plex requieren un cambio posterior con autenticación y pruebas específicas.

## Migration Plan

1. Construir y probar el módulo `webhookRelay`; iniciar SQLite en la ruta configurada y exigir credenciales/tópico antes de abrir el endpoint.
2. Desplegar primero en la red privada; configurar manualmente las conexiones Webhook de Radarr/Sonarr con URL y credenciales separadas y ejecutar sus pruebas `Test`.
3. En caso de rollback, deshabilitar o borrar las conexiones creadas manualmente y detener el servicio; conservar el archivo SQLite para reanudar entregas o archivarlo según la política del operador.
