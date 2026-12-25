# webhook-events Specification

## Purpose

Define la recepción segura y duradera de eventos Connect de Radarr y Sonarr, con una normalización explícita que permite correlacionarlos sin confundir descarga, importación ni disponibilidad en Plex.

## Requirements

### Requirement: Webhooks autenticados por instancia
El receptor SHALL aceptar JSON solo en una ruta configurada para la instancia y después de validar sus credenciales. SHALL limitar el cuerpo y rechazar entradas inválidas sin repetirlas en la respuesta.

#### Scenario: Credenciales válidas
- **WHEN** una instancia configurada envía un POST JSON dentro del límite con Basic Auth válido
- **THEN** el receptor procesa el evento y devuelve un acuse sin incluir datos del payload

#### Scenario: Autenticación ausente o incorrecta
- **WHEN** el POST no presenta credenciales válidas para esa instancia
- **THEN** el receptor devuelve 401 y no persiste el evento

#### Scenario: Payload inválido o demasiado grande
- **WHEN** el cuerpo no es un objeto JSON válido con `eventType`, excede el límite configurado o usa un tipo de contenido distinto de JSON
- **THEN** el receptor devuelve 400, 413 o 415 según corresponda y no persiste el evento

### Requirement: Normalización compatible con versiones
El receptor SHALL identificar el servicio y la versión de origen, normalizar los eventos conocidos de Radarr 7.x y Sonarr 4.x y tolerar campos adicionales. SHALL rechazar versiones no verificadas y reconocer explícitamente los tipos que no puede normalizar.

#### Scenario: Grab de cada servicio
- **WHEN** llega un fixture Grab de Radarr 7.x o Sonarr 4.x
- **THEN** se crea un evento `Grabbed` asociado a la instancia y al identificador de descarga

#### Scenario: Importación normal o upgrade
- **WHEN** llega `Download` sin `isUpgrade` verdadero
- **THEN** se crea un evento `Imported`
- **WHEN** llega `Download` con `isUpgrade` verdadero o un tipo Upgrade reconocido
- **THEN** se crea un evento `Upgraded`

#### Scenario: Incidencia, recuperación o fallo
- **WHEN** llega HealthIssue, HealthRestored, ManualInteractionRequired, DownloadFailed o ImportFailed en un fixture admitido
- **THEN** se normaliza al tipo de incidencia, recuperación o fallo correspondiente sin guardar el texto libre del error

#### Scenario: Versión no verificada o evento desconocido
- **WHEN** el origen declara una versión no admitida o un `eventType` válido que el normalizador no conoce
- **THEN** el receptor identifica la incompatibilidad, no inventa un tipo de evento y no publica un aviso multimedia

### Requirement: Etapas multimedia separadas
El modelo SHALL distinguir `DownloadCompleted`, `Imported`, `Upgraded` y `PlexIndexed`. Un evento *arr de tipo Download SHALL significar importación o upgrade, y nunca SHALL implicar por sí solo finalización del cliente de descarga ni indexación Plex.

#### Scenario: Importación no confirma Plex
- **WHEN** se recibe una importación desde Radarr o Sonarr
- **THEN** el evento queda como `Imported` o `Upgraded`, sin crear `DownloadCompleted` ni `PlexIndexed`

#### Scenario: Evento separado de otra etapa
- **WHEN** una fuente habilitada informa de finalización de descarga o indexación Plex
- **THEN** el evento conserva `DownloadCompleted` o `PlexIndexed` y no se fusiona con Import

### Requirement: Persistencia idempotente y correlación
El receptor SHALL persistir el evento y su entrega pendiente antes de confirmar la aceptación, deduplicar reenvíos y correlacionar grab/import/upgrade solo dentro de la misma instancia. SHALL evitar guardar el cuerpo original.

#### Scenario: Reenvío duplicado
- **WHEN** una instancia reenvía el mismo evento tras no recibir la respuesta anterior
- **THEN** el almacén conserva una sola fila lógica y el receptor devuelve un acuse de duplicado

#### Scenario: Correlación aislada por instancia
- **WHEN** Grab e Import comparten `downloadId` en una instancia, mientras otra instancia reutiliza el mismo identificador
- **THEN** Grab e Import de la primera instancia comparten correlación y la segunda queda aislada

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

### Requirement: Protección de datos sensibles
El servicio SHALL validar la autenticación en tiempo constante, SHALL leer credenciales solo de configuración externa y SHALL omitir credenciales, payload original, rutas locales y mensajes libres de logs y respuestas.

#### Scenario: Error de autenticación
- **WHEN** las credenciales no coinciden
- **THEN** la respuesta no revela cuál campo falló y los registros no contienen credenciales ni encabezados de autorización

#### Scenario: Evento con valores privados
- **WHEN** un payload incluye rutas locales, cabeceras o texto de error
- **THEN** la persistencia, la respuesta y los registros excluyen esos valores
