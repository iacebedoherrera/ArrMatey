# Proposal

## Why

El flujo Descubrir ya ofrece tendencias, populares y estrenos, pero no permite explorar un catálogo TMDB con filtros de año, género y mínimo de votos ni distinguir con claridad la fuente de las listas. Este cambio completa la alternativa de TMDB prevista para R06 y amplía Descubrir según R07, sin atribuir sus resultados a IMDb.

## What Changes

- Añadir listas de mejor valoradas para películas y series, con mínimo de votos y orden determinista.
- Permitir filtrar las listas por año y género, incluyendo consultas de 2026 con límites de fecha inclusivos.
- Usar los filtros de descubrimiento que Seerr expone como proxy de TMDB y conservar la paginación, la caché y los estados de error, vacío y sin conexión.
- Mostrar TMDB como fuente de los resultados y añadir su logotipo y aviso de atribución en Acerca de.
- Añadir pruebas para filtros, límites de página, fechas y estabilidad del orden.

## Capabilities

### New Capabilities

- `discovery-catalog`: listas de películas y series basadas en TMDB, con filtros, orden, paginación, caché y procedencia visible.

### Modified Capabilities

Ninguna.

## Impact

Afecta a los modelos, cliente, repositorio, casos de uso y ViewModel de Descubrir en `shared`; a las pantallas de categoría y Acerca de y sus recursos localizados en `composeApp`; y a sus pruebas. Se utilizará la API Seerr ya configurada para consultar el proxy de TMDB, sin introducir una clave TMDB nueva ni modificar las integraciones de Radarr/Sonarr.
