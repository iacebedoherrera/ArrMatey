# Spec Delta

## MODIFIED Requirements

### Requirement: Secciones de descubrimiento

Descubrir SHALL permitir navegar entre Para ti, Películas, Series y Listas, aplicar los filtros disponibles para la sección y abrir cualquier resultado en su ficha correspondiente. Listas SHALL exponer los catálogos de tendencias, películas populares, series populares y estrenos ya disponibles en `DiscoverViewModel`, reutilizando sus filtros, orden y paginación.

#### Scenario: Filtrar una sección de películas o series

- **GIVEN** que el catálogo de la sección contiene resultados
- **WHEN** el usuario aplica un filtro disponible
- **THEN** la lista muestra solo los resultados que cumplen el filtro y mantiene su procedencia visible

#### Scenario: Abrir un resultado desde cualquier sección

- **GIVEN** que se muestra una película o serie en una sección
- **WHEN** el usuario selecciona el resultado
- **THEN** se abre la ficha unificada para la identidad TMDB y el tipo de contenido seleccionados

#### Scenario: Abrir un catálogo desde Listas

- **GIVEN** que AM-17 está integrado y se muestran los catálogos disponibles
- **WHEN** el usuario selecciona una lista de películas o series
- **THEN** se abre su pantalla de categoría con filtros, orden, paginación y la procedencia TMDB visible

#### Scenario: La instancia Seerr no está configurada

- **GIVEN** que no hay una instancia Seerr seleccionada
- **WHEN** el usuario abre Descubrir
- **THEN** la pantalla muestra el estado existente de instancia no configurada y no intenta cargar catálogos

#### Scenario: El proveedor falla al cargar un catálogo

- **GIVEN** que la instancia Seerr no puede cargar la lista seleccionada
- **WHEN** se presenta la pantalla de categoría
- **THEN** muestra el estado de error u offline con la acción de reintento disponible y conserva resultados previos cuando existen

## ADDED Requirements

### Requirement: Recomendaciones en Para ti

Para ti SHALL mostrar recomendaciones personalizadas cuando el perfil Plex activo haya consentido y cumpla las condiciones de uso del historial; en los demás casos SHALL mostrar un catálogo general de tendencias o populares, con la procedencia indicada.

#### Scenario: «Para ti» tiene consentimiento e historial suficiente

- **GIVEN** que el perfil Plex activo consintió y su historial pasó la validación de identidad y permisos
- **WHEN** se abre «Para ti»
- **THEN** se muestra primero el ranking personalizado local y las categorías generales disponibles

#### Scenario: «Para ti» no puede personalizar

- **GIVEN** que falta consentimiento, identidad inequívoca, historial suficiente o permisos
- **WHEN** se abre «Para ti»
- **THEN** se muestra el fallback general de populares o tendencias y no se presenta como personalizado
