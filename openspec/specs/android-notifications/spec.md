# android-notifications Specification

## Purpose

Permite configurar y recibir en Android avisos de eventos multimedia por instancia, respetando los permisos del sistema, el idioma de la aplicación y las restricciones de entrega en segundo plano.

## Requirements

### Requirement: Preferencias por instancia y categoría de evento
La aplicación SHALL permitir activar o desactivar las categorías Grab, Descarga completada, Import, Mejora y Error para cada instancia. Un evento SHALL generar un aviso solo si la instancia y su categoría están activadas.

#### Scenario: Categoría desactivada
- **WHEN** llega un evento de una categoría desactivada para una instancia
- **THEN** la aplicación no publica ninguna notificación para ese evento

#### Scenario: Preferencias aisladas por instancia
- **WHEN** la misma categoría está activada en una instancia y desactivada en otra
- **THEN** solo los eventos de la instancia activada pueden generar avisos

#### Scenario: Importación de preferencias antiguas
- **WHEN** se abre una base de datos o copia de seguridad creada antes de las preferencias por evento
- **THEN** la aplicación conserva el interruptor global y asigna las categorías nuevas sin desactivar avisos previamente permitidos

### Requirement: Gestión del permiso de notificaciones
La aplicación SHALL consultar el permiso de Android antes de publicar avisos. Si el usuario lo deniega, SHALL conservar la configuración, explicar por qué no aparecen avisos y ofrecer un acceso a los ajustes de notificaciones de la aplicación.

#### Scenario: Permiso concedido
- **WHEN** llega un evento habilitado y Android permite notificaciones
- **THEN** la aplicación puede publicar el aviso en el canal correspondiente

#### Scenario: Permiso denegado
- **WHEN** el usuario activa notificaciones pero Android deniega el permiso
- **THEN** la aplicación no publica avisos y muestra una explicación con acceso a los ajustes del sistema

### Requirement: Presentación localizada por instancia y evento
La aplicación SHALL crear canales Android estables por instancia y categoría, y SHALL mostrar el tipo de evento y el nombre multimedia disponible en el idioma seleccionado. Los errores SHALL evitar incluir texto libre potencialmente sensible.

#### Scenario: Grab, Import y Error en español
- **WHEN** la interfaz usa español de España y llega un evento Grab, Import o Error habilitado
- **THEN** título, cuerpo y canal se muestran en español y describen correctamente la etapa del evento

#### Scenario: Nombre multimedia ausente
- **WHEN** un evento habilitado no contiene un nombre multimedia utilizable
- **THEN** el aviso usa un texto localizado genérico sin fallar ni mostrar valores internos del transporte

### Requirement: Recepción validada de eventos remotos
El receptor SHALL aceptar solo mensajes del ntfy configurado mediante TLS (salvo loopback) y credenciales de solo lectura. El sobre SHALL contener un identificador de evento estable, fuente, ID de instancia remota y tipo admitido. SHALL ignorar eventos inválidos, desconocidos o dirigidos a una instancia no configurada. La credencial SHALL guardarse cifrada mediante Android Keystore.

#### Scenario: Configuración del tópico privado
- **WHEN** la persona guarda URL, tópico y token de lectura válidos
- **THEN** ArrMatey inicia una sincronización y programa sondeos de ntfy con el intervalo periódico mínimo permitido por WorkManager

#### Scenario: Evento válido
- **WHEN** el transporte entrega un evento válido para una instancia configurada
- **THEN** la aplicación lo clasifica y aplica las preferencias antes de intentar publicar un aviso

#### Scenario: Evento inválido o no reconocido
- **WHEN** la carga no contiene los campos requeridos o declara un tipo no admitido
- **THEN** la aplicación no publica una notificación y no expone la carga ni credenciales en registros visibles

#### Scenario: ID de instancia remoto
- **WHEN** un mensaje de ntfy incluye un ID remoto asociado a una instancia ArrMatey
- **THEN** la aplicación aplica solo las preferencias de esa instancia y su fuente correspondiente

### Requirement: Reconexión sin avisos duplicados
La aplicación SHALL identificar de forma duradera cada evento por fuente, instancia remota e identificador estable del relay, para que un reenvío tras reconectar no produzca un segundo aviso visible. SHALL consultar los mensajes ntfy retenidos desde el cursor duradero anterior y SHALL evitar sondeos más frecuentes que los 15 minutos mínimos de WorkManager.

#### Scenario: Evento reenviado al reconectar
- **WHEN** el transporte vuelve a entregar un evento ya procesado después de una desconexión
- **THEN** la aplicación no vuelve a alertar por ese evento

#### Scenario: Evento pendiente recibido tras reconectar
- **WHEN** un evento nuevo y aún vigente llega después de recuperar la conexión
- **THEN** la aplicación lo procesa una sola vez de acuerdo con sus preferencias actuales

#### Scenario: Detención forzada y reanudación
- **WHEN** la persona vuelve a abrir ArrMatey tras forzar su detención
- **THEN** la aplicación vuelve a programar la sincronización y procesa los mensajes ntfy aún retenidos sin duplicar los ya procesados

### Requirement: Límites de entrega Android
La aplicación SHALL explicar que Doze, el ahorro de batería, la conectividad y la detención forzada pueden retrasar o impedir avisos. SHALL indicar que Android no permite a la aplicación reanudarse por su cuenta tras una detención forzada; la persona debe abrirla de nuevo.

#### Scenario: Aplicación detenida forzosamente
- **WHEN** Android mantiene la aplicación en estado de detención forzada
- **THEN** la aplicación informa de que no recibirá avisos hasta que la persona vuelva a abrirla

#### Scenario: Ahorro de batería o red no disponible
- **WHEN** Android o la red retrasan una entrega en segundo plano
- **THEN** la aplicación no afirma que la entrega sea inmediata y muestra la limitación en su ayuda de notificaciones

### Requirement: Historial local limitado de avisos
La aplicación SHALL persistir los avisos válidos de categorías habilitadas en un historial local consultable. SHALL conservar como máximo los 200 avisos más recientes y eliminar los más antiguos al superar ese límite.

#### Scenario: Aviso recibido con la aplicación en segundo plano
- **WHEN** ntfy entrega un evento válido y habilitado
- **THEN** el aviso queda disponible en el historial incluso después de cerrar y volver a abrir ArrMatey

#### Scenario: Se supera el límite del historial
- **WHEN** se guarda un aviso que deja más de 200 registros
- **THEN** la aplicación conserva los 200 más recientes y elimina los restantes

#### Scenario: Permiso Android denegado
- **WHEN** llega un evento válido y habilitado pero Android no permite publicar la notificación del sistema
- **THEN** la aplicación guarda el evento en su historial local sin publicar la notificación del sistema

### Requirement: Lectura y filtros del historial
La aplicación SHALL mostrar avisos leídos y no leídos, permitir cambiar el estado de lectura de cada aviso y filtrar por estado de lectura y tipo de evento.

#### Scenario: Filtrar avisos no leídos
- **WHEN** la persona activa el filtro de no leídos
- **THEN** el historial muestra solo avisos cuyo estado es no leído

#### Scenario: Cambiar el estado de lectura
- **WHEN** la persona marca un aviso como leído o no leído
- **THEN** el nuevo estado persiste y el aviso aparece u omite según los filtros activos

#### Scenario: Filtrar por tipo
- **WHEN** la persona selecciona un tipo de evento
- **THEN** el historial muestra solo avisos de ese tipo y conserva el filtro de lectura seleccionado

### Requirement: Navegación segura desde un aviso
Al pulsar un aviso del sistema o del historial, la aplicación SHALL abrir el destino identificado por sus identificadores estables y la instancia de origen. Si el destino falta, es ambiguo o ya no existe, SHALL abrir el historial en el aviso correspondiente.

#### Scenario: Aviso de película o serie con identidad válida
- **WHEN** un aviso identifica una película de Radarr o una serie de Sonarr con un ID de medio válido y una instancia configurada única
- **THEN** ArrMatey abre la ficha de ese medio en esa instancia

#### Scenario: Descarga con cliente configurado único
- **WHEN** un aviso de descarga incluye su ID y coincide con un único cliente configurado
- **THEN** ArrMatey abre los detalles de esa descarga en ese cliente

#### Scenario: Destino ausente, ambiguo o eliminado
- **WHEN** ArrMatey no puede resolver de forma única el medio o la descarga de un aviso
- **THEN** abre el aviso en el historial sin navegar a otro elemento por coincidencia parcial de título

### Requirement: Disponibilidad de Plex verificada por separado
La aplicación SHALL tratar una importación como un evento distinto de la disponibilidad en Plex. SHALL afirmar que un medio está disponible en Plex solo después de una consulta independiente que encuentre un único medio del mismo tipo y título, y del mismo año cuando el año esté disponible.

#### Scenario: Importación sin resultado confirmado en Plex
- **WHEN** llega una importación y no hay una coincidencia única confirmada por una consulta a Plex
- **THEN** el aviso describe la importación sin afirmar que el medio está disponible en Plex

#### Scenario: Coincidencia única confirmada en Plex
- **WHEN** una consulta independiente a Plex encuentra un único medio del mismo tipo y título y, cuando existe, año
- **THEN** la aplicación puede indicar que el medio está disponible en Plex

#### Scenario: Plex inaccesible o resultado ambiguo
- **WHEN** la consulta a Plex falla o devuelve varias coincidencias posibles
- **THEN** la aplicación no afirma disponibilidad y conserva la importación como estado independiente

### Requirement: Localización del historial de avisos
La aplicación SHALL localizar al inglés base y al español de España todos los títulos, filtros, estados vacíos, acciones y textos de disponibilidad que presente el historial.

#### Scenario: Historial en español de España
- **WHEN** el idioma de la aplicación es español de España
- **THEN** los filtros, acciones, estados y mensajes de disponibilidad se muestran en español

#### Scenario: Historial en el idioma base
- **WHEN** el idioma de la aplicación es inglés
- **THEN** los filtros, acciones, estados y mensajes de disponibilidad se muestran en inglés
