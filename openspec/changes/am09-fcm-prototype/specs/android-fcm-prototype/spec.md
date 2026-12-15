# Spec Delta

## Purpose

Define un receptor de prueba Android aislado para validar la llegada de mensajes FCM sintéticos sin habilitar transporte de notificaciones en la aplicación ArrMatey de producción.

## ADDED Requirements

### Requirement: El receptor de prueba valida el sobre sintético
El receptor SHALL aceptar únicamente mensajes de prueba con versión de esquema conocida e identificador sintético válido, y SHALL ignorar mensajes malformados o de otra versión.

#### Scenario: Mensaje sintético válido
- **WHEN** llega un mensaje de prueba con esquema `am09.fcm.synthetic.v1` e identificador válido
- **THEN** el procesador acepta el evento y emite una notificación genérica sin reutilizar campos entrantes

#### Scenario: Esquema o identificador inválido
- **WHEN** llega un mensaje sin el esquema esperado, con otra versión o sin identificador válido
- **THEN** el receptor lo ignora sin mostrar una notificación

### Requirement: La notificación de prueba no revela el payload
El prototipo SHALL mostrar solo texto genérico y no SHALL incluir datos del payload, identificadores, tokens ni contenido de servicios en la notificación.

#### Scenario: Evento sintético aceptado
- **WHEN** el receptor acepta un evento sintético válido
- **THEN** presenta una notificación con título y texto genéricos que no contienen campos del mensaje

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
