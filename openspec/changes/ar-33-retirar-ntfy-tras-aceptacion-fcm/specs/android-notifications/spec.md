# Spec Delta

## Purpose

Actualizar el contrato Android de recepción remota para que FCM sustituya a ntfy tras la aceptación de AR-29 y conserve preferencias, historial y deduplicación.

## MODIFIED Requirements

### Requirement: Recepción validada de eventos remotos

El receptor SHALL aceptar mensajes data-only de FCM con el esquema arrmatey.event.v1 y SHALL validar campos, origen, instancia y tipo antes de procesarlos. SHALL ignorar mensajes inválidos, desconocidos o dirigidos a una instancia no configurada. SHALL procesar mensajes válidos con el permiso, preferencias por instancia y ledger compartido. La credencial de instalación SHALL mantenerse protegida con Android Keystore; la app SHALL eliminar el token ntfy legacy solo después de preservar el ledger y abrirse la puerta de aceptación de AR-29.

#### Scenario: Evento FCM válido

- **WHEN** FCM entrega un sobre data-only válido para una instalación configurada
- **THEN** ArrMatey valida el sobre y aplica las preferencias de la instancia antes de crear un aviso local

#### Scenario: Evento inválido o instancia desconocida

- **WHEN** el mensaje no satisface el esquema o se dirige a una instancia local ausente
- **THEN** ArrMatey no presenta una notificación ni expone carga o credenciales en registros visibles

#### Scenario: Token ntfy legacy durante la actualización

- **WHEN** se abre una versión posterior a la retirada con preferencias ntfy antiguas
- **THEN** la aplicación confirma primero la migración del ledger y después elimina la configuración/token ntfy sin cambiar preferencias de eventos, canales ni estado de permisos

### Requirement: Reconexión sin avisos duplicados

La aplicación SHALL identificar de forma duradera cada evento por fuente, instancia remota e identificador estable del relay para que una repetición de FCM o un reintento del outbox no produzca un segundo aviso visible. SHALL conservar el ledger compartido por FCM durante la actualización desde ntfy. El cliente SHALL tratar los límites de entrega, reconexión, TTL, Doze y force-stop de acuerdo con evidencia de la versión instalable y no SHALL afirmar entrega inmediata ni reanudación tras force-stop.

#### Scenario: Evento FCM repetido

- **WHEN** FCM o el outbox repiten un evento ya procesado después de una desconexión
- **THEN** ArrMatey conserva una sola entrada lógica y no publica un segundo aviso visible

#### Scenario: Evento nuevo tras recuperar conectividad

- **WHEN** llega un evento FCM nuevo y vigente tras una interrupción de red
- **THEN** el worker existente lo procesa una sola vez de acuerdo con preferencias y permisos actuales

#### Scenario: Detención forzada

- **WHEN** la persona vuelve a abrir ArrMatey tras forzar su detención
- **THEN** la aplicación reanuda el registro o procesamiento que corresponda sin afirmar que Android entregó el mensaje mientras estaba detenida

### Requirement: Historial local limitado de avisos

La aplicación SHALL persistir los avisos válidos de categorías habilitadas recibidos mediante FCM en un historial local consultable. SHALL conservar como máximo los 200 avisos más recientes y eliminar los más antiguos al superar ese límite.

#### Scenario: Aviso FCM recibido en segundo plano

- **WHEN** FCM entrega un evento válido y habilitado en segundo plano
- **THEN** el aviso queda disponible en el historial incluso después de cerrar y volver a abrir ArrMatey

#### Scenario: Se supera el límite del historial

- **WHEN** se guarda un aviso que deja más de 200 registros
- **THEN** la aplicación conserva los 200 más recientes y elimina los restantes

#### Scenario: Permiso Android denegado

- **WHEN** llega un evento válido y habilitado pero Android no permite publicar la notificación del sistema
- **THEN** la aplicación guarda el evento en su historial local sin publicar la notificación del sistema
