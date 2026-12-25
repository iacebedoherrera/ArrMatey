# fcm-event-transport Specification

## Purpose

Define el envío seguro de eventos normalizados del relay a instalaciones ArrMatey mediante FCM HTTP v1, con identidad estable para aplicar preferencias y deduplicación en Android.

## Requirements

### Requirement: Sobre FCM versionado y mínimo
El relay SHALL enviar mensajes data-only con el esquema `arrmatey.event.v1`. El sobre SHALL contener únicamente `schema`, `source`, `instanceId`, `eventId`, `type` y `title` opcional.

#### Scenario: Evento multimedia normalizado
- **WHEN** se envía un evento Grab, Import, Upgrade o un error normalizado
- **THEN** el mensaje conserva su `eventId` estable, origen, instancia y tipo, y solo añade el título multimedia sanitizado cuando está disponible

#### Scenario: Reintento del mismo evento
- **WHEN** el outbox repite el envío del mismo evento
- **THEN** el sobre conserva el mismo `eventId` y la aplicación puede reconocerlo como duplicado lógico

### Requirement: Mensaje Android controlado por ArrMatey
El relay SHALL omitir `message.notification`, SHALL enviar `message.data` y SHALL establecer prioridad Android `NORMAL` y TTL `86400s`.

#### Scenario: FCM acepta un evento
- **WHEN** el relay publica un evento para una instalación activa
- **THEN** FCM recibe un mensaje data-only con prioridad `NORMAL` y caducidad de 24 horas para que ArrMatey aplique sus preferencias y decida si crea un aviso local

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

### Requirement: Autorización y protección de credenciales FCM
El relay SHALL autorizar FCM HTTP v1 con una identidad de servicio del servidor y el scope `firebase.messaging`. La clave SHALL proceder de configuración secreta protegida y SHALL quedar fuera de Git, imágenes, APK, respuestas y logs.

#### Scenario: Solicitud autorizada
- **WHEN** se envía un mensaje a FCM
- **THEN** el relay usa un token OAuth Bearer de vida corta derivado de la identidad configurada y no registra ese token ni la clave

#### Scenario: Credencial ausente o inválida
- **WHEN** falta el archivo secreto o FCM rechaza la autorización
- **THEN** el fallo queda observable sin incluir la clave, el token OAuth ni tokens de instalación

### Requirement: Tratamiento diferenciado de respuestas FCM
El relay SHALL tratar fallos de red, `UNAVAILABLE`, `INTERNAL` y `QUOTA_EXCEEDED` como transitorios, respetar `Retry-After`, limitar los intentos y conservar el evento como fallo terminal observable al agotarlos. SHALL invalidar por ID de instalación los tokens confirmados como no registrados, sin guardar ni revelar su valor.

#### Scenario: Rechazo transitorio
- **WHEN** FCM responde con cuota excedida o indisponibilidad temporal
- **THEN** el outbox reintenta con backoff acotado y respeta el tiempo mínimo indicado por FCM

#### Scenario: Token no registrado
- **WHEN** FCM devuelve `UNREGISTERED` o un error FCM específico de token inválido para una solicitud válida
- **THEN** el relay pide al registro de instalaciones que invalide ese destino por su ID y omite el token en logs y resultados

#### Scenario: Payload inválido o error de configuración
- **WHEN** FCM rechaza el mensaje por un error de payload, proyecto o autorización
- **THEN** el relay no marca el token como inválido y deja el fallo de publicación observable para su corrección
