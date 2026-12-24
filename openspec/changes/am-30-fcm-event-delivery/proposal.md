# Proposal

## Why

El relay ya persiste eventos normalizados y los publica por ntfy, pero ArrMatey necesita recibirlos por FCM para aplicar en el dispositivo sus preferencias y deduplicación. El envío debe conservar la identidad estable del evento, limitar reintentos y no presentar la aceptación de FCM como confirmación de entrega al móvil.

AR-32 está en «Review» en Kandev y sigue «En curso» en Jira. Su contrato de instalaciones ya contempla tokens cifrados, rotación y revocación, pero su implementación aún no está integrada en `custom`; esa dependencia seguirá identificada como bloqueada.

## What Changes

- Añadir al relay un publicador FCM HTTP v1 autorizado con credenciales de servicio protegidas solo en el servidor.
- Definir un sobre `arrmatey.event.v1` data-only con origen, instancia, ID estable, tipo y el título multimedia opcional.
- Fijar prioridad Android `NORMAL` y TTL `86400s`; ArrMatey decidirá la presentación y la deduplicación mediante `eventId`.
- Clasificar errores FCM, honrar `Retry-After`, limitar los reintentos y exponer los fallos terminales del outbox.
- Definir una frontera interna para consultar instalaciones activas e invalidar una instalación por ID cuando FCM indique que su token ya no está registrado; no integrar esa invalidación mientras AR-32 siga sin merge.
- Actualizar pruebas, configuración de despliegue y documentación de secretos, límites de entrega, validación y rollback.

## Capabilities

### New Capabilities

- `fcm-event-transport`: contrato y transporte HTTP v1 del relay para eventos normalizados dirigidos a instalaciones activas.

### Modified Capabilities

- `webhook-events`: precisar que el estado terminal de publicación refleja la aceptación o el fallo del transporte, no la recepción en un dispositivo.

## Impact

Cambios en `webhookRelay` (configuración, publicador, despacho, pruebas, README y Compose). No se incluyen credenciales en el repositorio ni se modifica el APK. La fuente real de instalaciones activas y la invalidación final dependen de la integración con AR-32.
