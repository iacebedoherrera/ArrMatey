# android-fcm-prototype Specification

## Purpose

Define un receptor de prueba Android aislado para validar la llegada de mensajes FCM sintéticos sin habilitar transporte de notificaciones en la aplicación ArrMatey de producción.

## Requirements

### Requirement: El receptor de prueba valida el sobre sintético data-only
Cuando el callback legacy recibe un mensaje data-only, el procesador SHALL aceptar únicamente la versión de esquema conocida y un identificador sintético válido, e SHALL ignorar datos malformados o de otra versión.

#### Scenario: Mensaje sintético válido
- **WHEN** `onMessageReceived` recibe `data` con esquema `am09.fcm.synthetic.v1` e identificador válido
- **THEN** el procesador acepta el evento y emite una notificación genérica sin reutilizar campos entrantes

#### Scenario: Esquema o identificador inválido
- **WHEN** `onMessageReceived` recibe `data` sin el esquema esperado, con otra versión o sin identificador válido
- **THEN** el receptor lo ignora sin mostrar una notificación

### Requirement: La notificación local de un mensaje data-only no revela el payload
Al aceptar un sobre data-only válido, el prototipo SHALL mostrar solo texto genérico y no SHALL incluir datos del payload, identificadores, tokens ni contenido de servicios.

#### Scenario: Evento sintético aceptado
- **WHEN** el receptor acepta un evento sintético válido
- **THEN** presenta una notificación con título y texto genéricos que no contienen campos del mensaje

### Requirement: El contrato de envío excluye bloques notification
Las pruebas físicas SHALL usar mensajes FCM legacy data-only de un sender confiable que omita el bloque `notification`; los mensajes con ese bloque están fuera del contrato del prototipo.

#### Scenario: Sender incluye notification con la app en segundo plano
- **WHEN** llega un mensaje FCM legacy con bloque `notification` mientras la app está en segundo plano
- **THEN** FCM/GMS lo enruta a la bandeja sin invocar `onMessageReceived`, por lo que la app no valida su esquema ni garantiza texto genérico

#### Scenario: Sender confiable envía solo data
- **WHEN** el sender confiable envía un payload sintético sin bloque `notification`
- **THEN** el procesamiento y la notificación local genérica solo ocurren si FCM invoca el callback y el parser acepta el sobre

### Requirement: El transporte de prueba permanece aislado
El receptor FCM SHALL pertenecer a un paquete Android de prueba distinto de la aplicación de producción y SHALL requerir configuración local del proyecto Firebase de prueba para recibir mensajes reales.

#### Scenario: Compilación sin configuración Firebase local
- **WHEN** no existe configuración Firebase local
- **THEN** el módulo y las pruebas del parser pueden compilar sin añadir configuración ni transporte a la aplicación de producción

#### Scenario: Instalación de la aplicación de prueba
- **WHEN** se instala el prototipo en un dispositivo con ArrMatey de producción
- **THEN** Android lo identifica como una aplicación separada y mantiene intactos el paquete, los permisos y los datos de producción

### Requirement: Los secretos de FCM no se exponen
El prototipo y su documentación SHALL mantener la configuración Firebase local y los tokens fuera del control de versiones, los logs y las notificaciones.

#### Scenario: Configuración o token disponible localmente
- **WHEN** el prototipo inicializa FCM o procesa mensajes
- **THEN** no escribe configuración, tokens ni credenciales en el repositorio ni en logs
