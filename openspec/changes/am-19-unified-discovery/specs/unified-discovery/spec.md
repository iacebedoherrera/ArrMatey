# Spec Delta

## Purpose

La capacidad de Descubrir unifica la navegación por catálogos de películas y series con fichas que muestran metadatos, fuentes y disponibilidad, y permite solicitar contenido sin crear solicitudes duplicadas.

## ADDED Requirements

### Requirement: Secciones de descubrimiento
Descubrir SHALL permitir navegar entre Para ti, Películas, Series y Listas, aplicar los filtros disponibles para la sección y abrir cualquier resultado en su ficha correspondiente.

#### Scenario: Filtrar una sección de películas o series
- **GIVEN** que el catálogo de la sección contiene resultados
- **WHEN** el usuario aplica un filtro disponible
- **THEN** la lista muestra solo los resultados que cumplen el filtro y mantiene su procedencia visible

#### Scenario: Abrir un resultado desde cualquier sección
- **GIVEN** que se muestra una película o serie en una sección
- **WHEN** el usuario selecciona el resultado
- **THEN** se abre la ficha unificada para la identidad TMDB y el tipo de contenido seleccionados

#### Scenario: El proveedor de Listas no está disponible
- **GIVEN** que el catálogo de AM-17 todavía no está integrado o su proveedor no está configurado
- **WHEN** el usuario abre Listas
- **THEN** Descubrir mantiene operativas las demás secciones y presenta un estado vacío o de indisponibilidad con la fuente identificada

### Requirement: Ficha con metadatos y procedencia
La ficha SHALL reutilizar los metadatos disponibles de la misma película o serie y SHALL identificar la fuente de cada puntuación o catálogo que presente.

#### Scenario: Metadatos de una película o serie
- **GIVEN** que una fuente devuelve póster, sinopsis o puntuación para el contenido
- **WHEN** se abre su ficha
- **THEN** la ficha muestra los datos disponibles y atribuye las puntuaciones y el catálogo a su fuente

#### Scenario: Una fuente opcional falla
- **GIVEN** que un proveedor opcional de puntuación o catálogo no está configurado o responde con error
- **WHEN** se abre Descubrir o una ficha
- **THEN** la pantalla conserva el resto de datos disponibles y no presenta la puntuación ausente como si existiera

### Requirement: Estado de disponibilidad unificado
La ficha SHALL combinar los estados conocidos de Plex, Arr y Seerr sin convertir una solicitud pendiente en contenido disponible.

#### Scenario: Contenido disponible en una biblioteca
- **GIVEN** que Plex o una biblioteca Arr confirma que hay archivos para el contenido
- **WHEN** se muestra su disponibilidad en la ficha
- **THEN** la ficha lo identifica como disponible y evita ofrecer una solicitud nueva

#### Scenario: Solicitud pendiente en Seerr
- **GIVEN** que Seerr informa que ya existe una solicitud o que el contenido está en procesamiento
- **WHEN** se muestra la ficha
- **THEN** la ficha muestra ese estado y no lo etiqueta como disponible ni habilita una solicitud duplicada

### Requirement: Solicitud idempotente desde la ficha
La ficha SHALL impedir solicitudes duplicadas para el mismo contenido y tipo mientras ya exista una solicitud, el contenido esté disponible o una solicitud equivalente esté en curso.

#### Scenario: Toques repetidos en solicitar
- **GIVEN** que se puede solicitar un contenido que aún no está disponible
- **WHEN** el usuario activa solicitar varias veces antes de recibir respuesta
- **THEN** se envía como máximo una solicitud y la ficha refleja el estado de envío

#### Scenario: Solicitud existente
- **GIVEN** que Seerr ya tiene una solicitud para el contenido
- **WHEN** el usuario abre la ficha
- **THEN** la acción de solicitud no crea una segunda solicitud y se muestra el estado existente
