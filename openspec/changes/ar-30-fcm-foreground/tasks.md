# Tasks

## 1. Despacho FCM independiente del estado de la interfaz

- [x] 1.1 Extraer la validación del sobre y la solicitud de encolado a un componente pequeño que no consulte el estado de la Activity; probar que un evento válido encola una sola vez su clave estable y que un sobre inválido no encola trabajo.
- [x] 1.2 Conectar `FcmInstallationMessagingService` al componente probado y verificar que sigue usando `FcmNotificationEventWorkScheduler` para entregar al procesador local compartido.

## 2. Validación de la integración Android

- [ ] 2.1 Ejecutar `./gradlew :composeApp:spotlessCheck :composeApp:lintDebug :composeApp:testDebugUnitTest :composeApp:assembleDebug --continue` y resolver cualquier fallo atribuible al cambio.

## Workflow follow-up

- Archivar el cambio OpenSpec después de validar la implementación.
- Abrir una PR hacia `custom`; si no hay bloqueos ni intervención necesaria, fusionarla y mover AR-30 a `Listo`.
