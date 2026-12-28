# Spec Delta

## Purpose

Actualizar el contrato Android de recepción remota para que FCM sustituya a ntfy tras la aceptación de AR-29 y conserve preferencias, historial y deduplicación.

## MODIFIED Requirements

### Requirement: Recepción validada de eventos remotos

El receptor SHALL validar mensajes data-only de FCM con el esquema `arrmatey.event.v1`, y SHALL ignorar sobres inválidos o dirigidos a instancias no configuradas. SHALL aplicar permiso, preferencias por instancia y ledger compartido. La credencial de instalación SHALL mantenerse protegida con Android Keystore. Tras confirmar la migración del ledger, SHALL eliminar la configuración y credencial ntfy legacy.

#### Scenario: Configuración del tópico privado

- **WHEN** se abre una versión actualizada que conserva configuración privada ntfy antigua
- **THEN** ArrMatey confirma primero la migración del ledger, elimina la configuración y credencial ntfy, y no programa sondeos ntfy

#### Scenario: Evento válido

- **WHEN** FCM entrega un sobre válido para una instancia configurada
- **THEN** ArrMatey valida el evento y aplica las preferencias de esa instancia antes de intentar publicar un aviso

#### Scenario: Evento inválido o no reconocido

- **WHEN** el sobre FCM carece de campos requeridos, declara un tipo no admitido o apunta a una instancia no configurada
- **THEN** la aplicación no publica una notificación ni expone la carga o credenciales en registros visibles

#### Scenario: ID de instancia remoto

- **WHEN** un mensaje FCM válido incluye el ID remoto asociado a una instancia ArrMatey
- **THEN** la aplicación aplica solo las preferencias de esa instancia y su fuente correspondiente

### Requirement: Reconexión sin avisos duplicados

La aplicación SHALL deduplicar de forma duradera por fuente, instancia remota e identificador estable del relay. SHALL conservar el ledger durante la migración a FCM. SHALL respetar los límites de TTL, Doze y force-stop, sin prometer entrega inmediata ni reanudación automática tras force-stop.

#### Scenario: Evento reenviado al reconectar

- **WHEN** FCM o el outbox vuelven a entregar un evento ya procesado tras reconectar
- **THEN** la aplicación conserva una sola entrada lógica y no publica un segundo aviso visible

#### Scenario: Evento pendiente recibido tras reconectar

- **WHEN** llega un evento FCM nuevo y vigente después de recuperar la conexión
- **THEN** la aplicación lo procesa una sola vez de acuerdo con las preferencias y permisos actuales

#### Scenario: Detención forzada y reanudación

- **WHEN** la persona vuelve a abrir ArrMatey tras forzar su detención
- **THEN** la aplicación procesa los mensajes disponibles según TTL y estado del ledger, sin afirmar que Android entregó el mensaje mientras estaba detenida

### Requirement: Historial local limitado de avisos

La aplicación SHALL persistir los avisos FCM válidos de categorías habilitadas en un historial local consultable. SHALL conservar como máximo los 200 avisos más recientes.

#### Scenario: Aviso recibido con la aplicación en segundo plano

- **WHEN** FCM entrega un evento válido y habilitado en segundo plano
- **THEN** el aviso queda disponible en el historial incluso después de cerrar y volver a abrir ArrMatey

#### Scenario: Se supera el límite del historial

- **WHEN** se guarda un aviso que deja más de 200 registros
- **THEN** la aplicación conserva los 200 más recientes y elimina los restantes

#### Scenario: Permiso Android denegado

- **WHEN** llega un evento válido y habilitado pero Android no permite publicar la notificación del sistema
- **THEN** la aplicación guarda el evento en su historial local sin publicar la notificación del sistema
