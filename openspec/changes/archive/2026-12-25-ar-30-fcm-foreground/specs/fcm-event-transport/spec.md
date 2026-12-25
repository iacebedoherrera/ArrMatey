# Spec Delta

## MODIFIED Requirements

### Requirement: Recepción y deduplicación local en ArrMatey
ArrMatey SHALL validar el esquema y los campos permitidos del sobre FCM, resolver la instancia local correspondiente, aplicar sus preferencias y deduplicar por la combinación estable de origen, instancia remota e `eventId` antes de presentar un aviso local.

#### Scenario: Evento FCM con formato válido
- **WHEN** Android recibe `arrmatey.event.v1` con origen, instancia, ID y tipo válidos
- **THEN** procesa el evento mediante el mismo historial, preferencias por instancia y clave de notificación usados por ntfy

#### Scenario: Reintento recibido por ambos transportes
- **WHEN** ntfy y FCM entregan el mismo `source`, `instanceId` y `eventId`
- **THEN** ArrMatey conserva una sola entrada lógica y una sola notificación identificada por la clave estable

#### Scenario: Sobre FCM inválido o tipo no admitido
- **WHEN** el mensaje contiene una versión, identidad, campo o tipo no admitido
- **THEN** Android no presenta una notificación a partir de ese mensaje

#### Scenario: Evento FCM recibido con ArrMatey visible
- **WHEN** Android recibe un evento FCM válido mientras ArrMatey está en primer plano
- **THEN** ArrMatey aplica las mismas preferencias, historial, deduplicación y política de presentación Android que en segundo plano, respetando los permisos y canales configurados y sin añadir una interacción exclusiva dentro de la app

#### Scenario: Dispositivo desconectado más allá del TTL
- **WHEN** el dispositivo no puede recibir el mensaje durante más de 24 horas
- **THEN** FCM puede descartarlo y el relay no afirma que el dispositivo lo recibió
