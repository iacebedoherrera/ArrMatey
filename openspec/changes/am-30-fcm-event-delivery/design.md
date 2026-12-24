# Design

## Context

`webhookRelay` normaliza eventos, los persiste una vez por `eventId` en SQLite y entrega cada fila pendiente mediante `EventPublisher`. El dispatcher actual trata cualquier excepción como transitoria y marca el éxito como `DELIVERED`. La integración de instalaciones de AR-32 está en «Review» y no forma parte todavía de la rama `custom`.

## Goals / Non-Goals

**Goals:** mantener un sobre pequeño y estable, autorizar FCM HTTP v1 desde el servidor, distinguir fallos reintentables y permanentes, y dejar una interfaz interna para la fuente de instalaciones de AR-32.

**Non-Goals:** cambiar la app Android, duplicar el almacenamiento de instalaciones de AR-32, garantizar entrega o presentación en el dispositivo, o retirar ntfy antes de validar la ruta FCM completa.

## Decisions

- **Datos en lugar de `notification`:** enviar `message.data` con esquema `arrmatey.event.v1` y los campos `schema`, `source`, `instanceId`, `eventId`, `type` y `title` opcional. Así ArrMatey puede aplicar preferencias y deduplicación antes de mostrar nada.
- **Entrega Android:** usar prioridad `NORMAL` y TTL `86400s`. Los eventos multimedia no requieren interacción inmediata y las preferencias locales pueden suprimir un aviso; una prioridad alta de datos puede penalizarse si no termina en una notificación visible. El TTL limita cuánto tiempo conserva FCM avisos antiguos.
- **Autorización:** usar `google-auth-library-oauth2-http` con un archivo JSON de cuenta de servicio montado como secreto. `FCM_PROJECT_ID` identifica el proyecto destino y `GOOGLE_APPLICATION_CREDENTIALS` apunta al archivo solo dentro del servidor. La identidad solicita el scope `firebase.messaging` y la biblioteca gestiona los tokens OAuth de vida corta.
- **HTTP v1:** publicar una petición por instalación en `projects/{projectId}/messages:send`. Cada respuesta se clasifica por estado HTTP, estado FCM específico y cabecera `Retry-After`; las excepciones no incluyen token de instalación, token OAuth ni cuerpo de error.
- **Registro de instalaciones:** mantener `FcmInstallationTargetSource` como límite interno para obtener destinos activos e invalidar por ID. No crear un almacén paralelo. El adaptador concreto contra AR-32 queda pendiente de su merge y revisión; hasta entonces no se activa la publicación FCM en `Main`.
- **Outbox y duplicados:** registrar `ACCEPTED_BY_TRANSPORT` tras un 2xx, nunca como confirmación de dispositivo. Los reintentos conservan el mismo `eventId`; no hay garantía exactly-once con FCM y una respuesta perdida puede repetir un envío ya aceptado, por lo que el cliente debe deduplicar por la identidad estable.
- **Tokens inválidos:** invalidar solo ante `UNREGISTERED` o un código FCM específico de token inválido. Un 400 genérico o un error de `google.rpc.BadRequest` no invalida el destino, porque puede señalar un payload defectuoso.
- **Secretos locales:** en Compose, montar el JSON mediante un secreto de Docker desde una ruta local ignorada por Git. En pruebas, usar un servidor HTTP local y un proveedor de token falso; no hacen falta credenciales ni un proyecto Firebase real.

## Risks / Trade-offs

- [Riesgo] Un 2xx de FCM confirma solo la aceptación de la solicitud → el estado y la documentación distinguen aceptación del transporte de recepción en Android.
- [Riesgo] La expiración del TTL descarta eventos pendientes en dispositivos desconectados → TTL de 24 horas explícito y límite documentado; el outbox conserva su estado de aceptación por FCM.
- [Riesgo] Un fallo parcial de fan-out puede reenviar a instalaciones que ya aceptaron el evento → conservar `eventId` en cada reintento y exigir deduplicación en ArrMatey.
- [Riesgo] Integrar contra una revisión de AR-32 que aún no está en `custom` puede romper el build o invalidar destinos prematuramente → mantener la frontera interna sin adaptador runtime hasta que AR-32 se integre.
- [Riesgo] Claves de servicio copiadas al host pueden filtrarse → provisionar mediante gestor de secretos o archivo de permisos restrictivos y nunca incorporarlo a imágenes o control de versiones.

## Migration Plan

1. Desplegar la imagen nueva con la ruta ntfy actual y validar el relay/outbox; el transporte FCM permanece sin activar hasta integrar AR-32.
2. Tras la revisión y merge de AR-32, conectar su registro de instalaciones al publicador, provisionar el secreto FCM y habilitar FCM en un entorno de prueba.
3. Confirmar autorización, mapeo, reintentos, TTL, invalidación sanitizada y deduplicación en un dispositivo autorizado antes de decidir el cambio de transporte.
4. Para rollback, detener el relay, restaurar la imagen anterior y mantener el volumen SQLite. No borrar ni sustituir la clave Firebase durante el rollback.

## Open Questions

Ninguna. La activación y la invalidación están condicionadas al merge de AR-32, no a una decisión pendiente.
