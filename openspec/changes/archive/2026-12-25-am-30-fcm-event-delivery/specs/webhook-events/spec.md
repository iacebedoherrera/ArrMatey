# Spec Delta

## MODIFIED Requirements

### Requirement: Entrega reintentable
La entrega al transporte SHALL usar una cola duradera, reintentos con backoff acotado y estado terminal observable. Un error del transporte SHALL conservar el evento para reintento sin requerir que Radarr o Sonarr vuelvan a enviarlo. La aceptación HTTP del transporte SHALL significar únicamente que el proveedor aceptó la solicitud; no SHALL afirmar que un dispositivo recibió o mostró el aviso.

#### Scenario: Reintento después de fallo del transporte
- **WHEN** el transporte rechaza temporalmente una entrega persistida y luego vuelve a aceptar solicitudes
- **THEN** el dispatcher reintenta según el backoff y guarda el evento como aceptado por el transporte tras una respuesta satisfactoria

#### Scenario: Reinicio con entrega pendiente
- **WHEN** el servicio se reinicia mientras hay una entrega pendiente
- **THEN** recupera esa entrega de SQLite y continúa los reintentos

#### Scenario: Aceptación de FCM sin acuse del dispositivo
- **WHEN** FCM devuelve una respuesta HTTP satisfactoria para un mensaje
- **THEN** el relay registra solo la aceptación por FCM y no infiere recepción, presentación ni lectura en Android
