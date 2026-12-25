# Design

## Context

`webhookRelay` normaliza eventos, los persiste una vez por `eventId` en SQLite y entrega cada fila pendiente mediante `EventPublisher`. El dispatcher distingue fallos reintentables y permanentes, y registra el éxito como `ACCEPTED_BY_TRANSPORT`. AR-32 ya está integrada en `custom`; su `FcmInstallationStore` protege los tokens y expone altas, rotación, revocación e instalaciones activas.

## Goals / Non-Goals

**Goals:** mantener un sobre pequeño y estable, autorizar FCM HTTP v1 desde el servidor, distinguir fallos reintentables y permanentes, conectar el almacén real de instalaciones y aplicar preferencias y deduplicación en Android.

**Non-Goals:** duplicar el almacenamiento de instalaciones de AR-32, garantizar entrega o presentación en el dispositivo, o retirar ntfy antes de validar la ruta FCM completa.

## Decisions

- **Datos en lugar de `notification`:** enviar `message.data` con esquema `arrmatey.event.v1` y los campos `schema`, `source`, `instanceId`, `eventId`, `type` y `title` opcional. Así ArrMatey puede aplicar preferencias y deduplicación antes de mostrar nada.
- **Entrega Android:** usar prioridad `NORMAL` y TTL `86400s`. Los eventos multimedia no requieren interacción inmediata y las preferencias locales pueden suprimir un aviso; una prioridad alta de datos puede penalizarse si no termina en una notificación visible. El TTL limita cuánto tiempo conserva FCM avisos antiguos.
- **Autorización:** usar `google-auth-library-oauth2-http` con un archivo JSON de cuenta de servicio montado como secreto. `FCM_PROJECT_ID` identifica el proyecto destino y `GOOGLE_APPLICATION_CREDENTIALS` apunta al archivo solo dentro del servidor. La identidad solicita el scope `firebase.messaging` y la biblioteca gestiona los tokens OAuth de vida corta.
- **HTTP v1:** publicar una petición por instalación en `projects/{projectId}/messages:send`. Cada respuesta se clasifica por estado HTTP, estado FCM específico y cabecera `Retry-After`; las excepciones no incluyen token de instalación, token OAuth ni cuerpo de error.
- **Registro de instalaciones:** mantener `FcmInstallationTargetSource` como límite interno y adaptarlo al `FcmInstallationStore` ya integrado. La invalidación compara el token que falló con el token almacenado y solo lo borra si no hubo una rotación concurrente. No se crea un almacén paralelo.
- **Selección del transporte:** `NOTIFICATION_TRANSPORT=fcm` activa HTTP v1 y requiere proyecto, archivo de cuenta de servicio y claves protegidas del registro. `ntfy` sigue como valor predeterminado y ruta de rollback.
- **Recepción Android:** validar el esquema y los campos permitidos en shared, encolar el evento con WorkManager y usar el procesador local compartido. El ledger persistente se comparte entre ntfy y FCM y sobrevive al borrado de la configuración ntfy.
- **Outbox y duplicados:** registrar `ACCEPTED_BY_TRANSPORT` tras un 2xx, nunca como confirmación de dispositivo. Los reintentos conservan el mismo `eventId`; no hay garantía exactly-once con FCM y una respuesta perdida puede repetir un envío ya aceptado, por lo que el cliente debe deduplicar por la identidad estable.
- **Tokens inválidos:** invalidar solo ante `UNREGISTERED` o un código FCM específico de token inválido. Un 400 genérico o un error de `google.rpc.BadRequest` no invalida el destino, porque puede señalar un payload defectuoso.
- **Secretos locales:** en Compose, montar el JSON mediante un secreto de Docker desde una ruta local ignorada por Git. En pruebas, usar un servidor HTTP local y un proveedor de token falso; no hacen falta credenciales ni un proyecto Firebase real.

## Risks / Trade-offs

- [Riesgo] Un 2xx de FCM confirma solo la aceptación de la solicitud → el estado y la documentación distinguen aceptación del transporte de recepción en Android.
- [Riesgo] La expiración del TTL descarta eventos pendientes en dispositivos desconectados → TTL de 24 horas explícito y límite documentado; el outbox conserva su estado de aceptación por FCM.
- [Riesgo] Un fallo parcial de fan-out puede reenviar a instalaciones que ya aceptaron el evento → conservar `eventId` en cada reintento y exigir deduplicación en ArrMatey.
- [Riesgo] La rotación de token puede coincidir con una respuesta tardía `UNREGISTERED` del token anterior → invalidar de forma condicional comparando el token rechazado con el registro activo.
- [Riesgo] Claves de servicio copiadas al host pueden filtrarse → provisionar mediante gestor de secretos o archivo de permisos restrictivos y nunca incorporarlo a imágenes o control de versiones.

## Migration Plan

1. Provisionar las claves de instalación y la cuenta de servicio fuera del repositorio y del contexto de build.
2. Mantener `NOTIFICATION_TRANSPORT=ntfy` hasta validar configuración, publicación HTTP v1, invalidación, recepción Android y deduplicación con pruebas automatizadas.
3. Habilitar `NOTIFICATION_TRANSPORT=fcm` en un entorno autorizado. La aceptación HTTP de FCM no cuenta como prueba de recepción en un dispositivo; la prueba física requiere un proyecto Firebase de prueba.
4. Para rollback, cambiar `NOTIFICATION_TRANSPORT=ntfy` y mantener el volumen SQLite. Los eventos ya aceptados por FCM no se reencolan automáticamente.

## Open Questions

Ninguna.
