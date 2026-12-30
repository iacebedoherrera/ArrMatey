# Proposal

## Why

ArrMatey solo consulta el token FCM desde Developer settings y el relay no mantiene destinatarios instalados. AM-31 necesita asociar cada token con una instalación autorizada para que el publicador posterior pueda entregar avisos, retirar tokens rotados y revocar dispositivos sin convertir el token FCM en una credencial.

## What Changes

- Añadir al relay alta de propietario, credenciales de gestión por instalación, renovación y revocación; no exponer tokens mediante endpoints de lectura.
- Cifrar los tokens FCM en SQLite con una clave externa a la base de datos y autenticar el alta mediante una clave de propietario provisionada fuera de banda.
- Registrar el token actual al iniciar y los cambios de `onNewToken`; reintentar errores de red con WorkManager sin guardar el token en la cola de trabajo.
- Guardar en Android Keystore las credenciales de alta y gestión de la instalación, y ofrecer configuración y retirada explícita en los ajustes de notificaciones.
- Mantener la consulta y copia manual del token en Developer settings solo como herramienta de diagnóstico.
- Añadir pruebas del ciclo de vida, aislamiento entre instalaciones, solicitudes no autorizadas, cifrado y reintentos del cliente.

## Capabilities

### New Capabilities

- `fcm-installations`: alta autenticada de instalaciones Android, ciclo de vida del token FCM y protección de las credenciales y tokens.

### Modified Capabilities

## Impact

- `webhookRelay`: configuración, API HTTP, almacenamiento SQLite, cifrado, pruebas y documentación de despliegue.
- `composeApp`: servicio Firebase Messaging, registro en segundo plano, almacenamiento Android Keystore, configuración de relay y Developer settings.
- OpenSpec: nueva capacidad para el ciclo de vida de las instalaciones FCM.
