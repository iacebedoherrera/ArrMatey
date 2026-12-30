# Spec Delta

## Purpose

Mantener el contrato de eventos FCM independiente de un transporte ntfy retirado.

## MODIFIED Requirements

### Requirement: Recepción y deduplicación local en ArrMatey

ArrMatey SHALL validar el sobre FCM, resolver la instancia local, aplicar sus preferencias y deduplicar por origen, instancia remota e `eventId`. La deduplicación SHALL persistir a través de reintentos FCM y actualizaciones desde versiones que usaban ntfy.

#### Scenario: Evento FCM con formato válido

- **WHEN** Android recibe arrmatey.event.v1 con origen, instancia, ID y tipo válidos
- **THEN** procesa el evento mediante el historial, preferencias por instancia y clave estable de notificación de Android

#### Scenario: Reintento FCM del mismo evento

- **WHEN** FCM o el outbox entregan de nuevo el mismo source, instanceId y eventId
- **THEN** ArrMatey conserva una sola entrada lógica y una sola notificación identificada por la clave estable

#### Scenario: Reintento recibido por ambos transportes

- **WHEN** una instalación actualizada conserva el registro de un evento ntfy y FCM reintenta ese mismo `source`, `instanceId` y `eventId`
- **THEN** ArrMatey conserva una sola entrada lógica y una sola notificación identificada por la clave estable

#### Scenario: Actualización desde instalaciones ntfy

- **WHEN** ArrMatey recibe FCM después de actualizar una instalación con historial de deduplicación ntfy
- **THEN** conserva la identidad estable migrada y no vuelve a avisar de los eventos ya completados

#### Scenario: Sobre FCM inválido o tipo no admitido

- **WHEN** el mensaje contiene una versión, identidad, campo o tipo no admitido
- **THEN** Android no presenta una notificación a partir de ese mensaje

#### Scenario: Evento FCM recibido con ArrMatey visible

- **WHEN** Android recibe un evento FCM válido mientras ArrMatey está en primer plano
- **THEN** ArrMatey aplica las mismas preferencias, historial, deduplicación y política de presentación Android que en segundo plano, respetando los permisos y canales configurados y sin añadir una interacción exclusiva dentro de la app

#### Scenario: Dispositivo desconectado más allá del TTL

- **WHEN** el dispositivo no puede recibir el mensaje durante más de 24 horas
- **THEN** FCM puede descartarlo y el relay no afirma que el dispositivo lo recibió
