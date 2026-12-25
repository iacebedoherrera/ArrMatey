# Proposal

## Why

El relay ya persiste eventos normalizados y los publica por ntfy, pero ArrMatey necesita recibirlos por FCM para aplicar en el dispositivo sus preferencias y deduplicación. El envío debe conservar la identidad estable del evento, limitar reintentos y no presentar la aceptación de FCM como confirmación de entrega al móvil.

AR-32 ya está integrada en `custom` mediante la PR #32 (`ccde075b`) y Jira la muestra como «Listo». AM-30 usará su almacén cifrado y su contrato de credenciales por instalación para dirigir eventos e invalidar tokens no registrados.

## What Changes

- Añadir al relay un publicador FCM HTTP v1 autorizado con credenciales de servicio protegidas solo en el servidor.
- Definir un sobre `arrmatey.event.v1` data-only con origen, instancia, ID estable, tipo y el título multimedia opcional.
- Fijar prioridad Android `NORMAL` y TTL `86400s`; ArrMatey decidirá la presentación y la deduplicación mediante `eventId`.
- Clasificar errores FCM, honrar `Retry-After`, limitar los reintentos y exponer los fallos terminales del outbox.
- Adaptar el almacén de AR-32 para enumerar solo destinos activos e invalidar de forma condicional el token que FCM rechazó, sin borrar una rotación más reciente.
- Habilitar la selección explícita de FCM en el runtime y conservar ntfy como opción de rollback.
- Recibir el sobre data-only en Android, aplicar preferencias por instancia y deduplicar con la misma identidad estable que ntfy.
- Actualizar pruebas, configuración de despliegue y documentación de secretos, límites de entrega, validación y rollback.

## Capabilities

### New Capabilities

- `fcm-event-transport`: contrato y transporte HTTP v1 del relay para eventos normalizados dirigidos a instalaciones activas.

### Modified Capabilities

- `webhook-events`: precisar que el estado terminal de publicación refleja la aceptación o el fallo del transporte, no la recepción en un dispositivo.

## Impact

Cambios en `webhookRelay` (configuración, publicador, despacho, pruebas, README y Compose), `shared` (parser del sobre FCM) y `composeApp` (recepción local y deduplicación). No se incluyen credenciales Firebase en el repositorio, imagen ni APK.
