# Proposal

## Why

AM-09 necesita validar recepción FCM en el POCO X8 Pro sin alterar el comportamiento ni los permisos de la app instalada. Las fuentes oficiales consultadas sitúan `AndroidConfigV2` y su cliente en Preview/EAP, mientras `firebase-messaging:26.0.3` es la versión estable actual; el prototipo usará esta última y limitará sus resultados a la API legacy de recepción.

## What Changes

- Añadir una app Android de prueba separada con package ID propio, servicio FCM y canal de notificación genérico.
- Aceptar únicamente payloads sintéticos versionados; probar parseo y despacho con tests unitarios que no necesitan Firebase ni dispositivo.
- Habilitar configuración local de un Firebase test app sin incluir su archivo en Git ni imprimir configuración, tokens u otros secretos.
- No añadir sender, no conectar la app de producción al servicio y no desplegar ni cambiar infraestructura.

## Capabilities

### New Capabilities
- `android-fcm-prototype`: recepción aislada de payloads sintéticos FCM y aviso genérico para pruebas Android.

### Modified Capabilities
- Ninguna; el comportamiento de la app principal y su manifiesto no cambian.

## Impact

- Nuevo módulo `fcmPrototype` con ID `com.dnfapps.arrmatey.fcmprototype`, Firebase Messaging estable `26.0.3` y plugin Google Services `4.6.0` solo cuando exista configuración local de prueba.
- OpenSpec añade un spec para el receptor prototipo. Gradle y las pruebas unitarias deben poder funcionar sin `google-services.json`; una recepción física FCM requiere registrar ese package en el proyecto Firebase de pruebas y colocar el archivo local ignorado en el módulo.
- El prototipo solicitará permisos de notificación solo para su propio package. No cambiará, instalará ni desinstalará `com.dnfapps.arrmatey` versión `1.2.2`.
