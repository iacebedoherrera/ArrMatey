# Proposal

## Why

El receptor FCM actual procesa los mensajes data-only con el mismo worker tanto si ArrMatey está visible como si está en segundo plano, pero el contrato no fija ese comportamiento. AR-30 debe dejarlo explícito y protegido frente a futuras rutas de ciclo de vida que pudieran separar el historial, las preferencias o la notificación Android existentes.

## What Changes

- Especificar que un evento FCM válido recibido con ArrMatey visible sigue el mismo procesamiento local y la misma presentación Android que un evento recibido en segundo plano.
- Añadir una prueba de regresión del despacho FCM que confirme que la validación del sobre determina si se encola el worker, sin una ruta alternativa ligada al estado de la interfaz.
- Mantener intacta la validación de entrega instalable de AR-29 y la dependencia de AR-33 respecto a la aceptación de la migración FCM.

## Capabilities

### New Capabilities

Ninguna.

### Modified Capabilities

- `fcm-event-transport`: explicitar el procesamiento de eventos con la app visible mediante el mismo historial, preferencias, deduplicación y notificación local.

## Impact

Se verán afectados el contrato OpenSpec de transporte FCM, el punto de entrada Android `FcmInstallationMessagingService` y su prueba de despacho. No cambian el formato del sobre, los endpoints, las preferencias, la navegación ni los componentes de interfaz.
