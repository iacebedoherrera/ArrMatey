# Spec Delta

## ADDED Requirements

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
