# arr-connect-webhook-setup Specification

## Purpose

Definir la configuración manual y automatizada de webhooks Connect de Radarr/Sonarr hacia `webhookRelay`, preservando integraciones existentes y limitando las acciones destructivas a registros creados por ArrMatey.

## Requirements

### Requirement: Configuración manual y consentimiento explícito

ArrMatey SHALL mostrar los datos necesarios para crear a mano una conexión Connect compatible y SHALL solicitar confirmación explícita antes de crear o modificar una conexión por API.

#### Scenario: El usuario elige configuración manual

- **WHEN** el usuario abre la guía manual de una instancia Radarr/Sonarr
- **THEN** ArrMatey muestra la URL webhook y eventos compatibles sin modificar Connect

#### Scenario: El usuario confirma configuración automatizada

- **WHEN** el usuario confirma la creación por API tras revisar el destino
- **THEN** ArrMatey intenta crear solo la conexión de ArrMatey en esa instancia

### Requirement: Detección e idempotencia

ArrMatey SHALL inspeccionar las conexiones existentes antes de crear y SHALL evitar crear una segunda conexión para el mismo destino. SHALL conservar sin cambios las entradas existentes no creadas por ArrMatey.

#### Scenario: Configuración repetida

- **WHEN** se solicita de nuevo la configuración que ArrMatey ya creó
- **THEN** ArrMatey encuentra la misma entrada y no crea otra

#### Scenario: Destino configurado por otra persona

- **WHEN** una conexión existente ya apunta al mismo endpoint
- **THEN** ArrMatey la identifica como existente, no la modifica y no crea un duplicado

### Requirement: Prueba de conexión

ArrMatey SHALL permitir probar el destino mediante el endpoint de prueba Connect de la instancia sin guardar una nueva conexión.

#### Scenario: Prueba de entrega

- **WHEN** se prueba una configuración webhook válida
- **THEN** Radarr/Sonarr ejecuta una prueba de Connect y ArrMatey informa del resultado sin persistir la configuración

### Requirement: Fallos no destructivos

ArrMatey SHALL detener la configuración si no puede leer el estado actual o la API rechaza permisos. SHALL not delete or overwrite existing connections after permission errors or partial failures.

#### Scenario: Permiso insuficiente

- **WHEN** la API rechaza la lectura, prueba o creación por permisos inválidos
- **THEN** ArrMatey informa del fallo y deja intactas las conexiones existentes

#### Scenario: Fallo parcial

- **WHEN** falla una operación tras una lectura correcta
- **THEN** ArrMatey no elimina ni reemplaza ninguna entrada existente

### Requirement: Desactivación y rollback acotados

ArrMatey SHALL desactivar poniendo a `false` todos los triggers de evento admitidos por la entrada propia y SHALL permitir revertirlo restaurando los que estaban activos antes de la desactivación. SHALL borrar únicamente un registro creado por ArrMatey cuya identidad y destino sigan coincidiendo con los datos locales de propiedad.

#### Scenario: Desactivar y reactivar

- **WHEN** el usuario desactiva y luego vuelve a activar la conexión creada por ArrMatey
- **THEN** la entrada se conserva y su estado alterna entre desactivado y activado

#### Scenario: Rollback de una conexión propia

- **WHEN** el usuario confirma eliminar una conexión creada por ArrMatey
- **THEN** ArrMatey borra solo esa entrada si su ID y destino coinciden con el registro local de propiedad

#### Scenario: Registro ajeno o cambiado

- **WHEN** no hay registro de propiedad o el ID/destino del registro remoto cambió
- **THEN** ArrMatey no borra ni modifica la entrada
