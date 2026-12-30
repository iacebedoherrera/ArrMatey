# unified-media-details Specification

## Purpose

Presentar detalles agregados de películas y series con proveedores y métricas identificados, incluyendo puntuaciones y votos TMDB cuando estén disponibles.

## Requirements

### Requirement: Proveedor y detalles de rating

ArrMatey SHALL mostrar el promedio y el número de votos TMDB en los detalles de películas y series cuando los valores estén disponibles. Si existe una respuesta directa por IMDb ID, SHALL mostrar la fecha más reciente de cambio de los campos de voto reportada por TMDB, o la fecha local de consulta si no hay cambio observado. La interfaz SHALL identificar la insignia como TMDB y SHALL NOT mostrar ratings IMDb como parte de esta cabecera.

#### Scenario: Respuesta directa TMDB disponible

- **WHEN** la consulta TMDB devuelve una única coincidencia válida para el tipo del elemento
- **THEN** la cabecera SHALL mostrar su promedio, votos y fecha observada junto al logo TMDB

#### Scenario: Faltan valores directos

- **WHEN** no hay respuesta directa válida pero Arr o Seerr aportan puntuación TMDB
- **THEN** la cabecera SHALL usar los valores TMDB existentes, incluyendo votos cuando estén disponibles, sin asignarles una fecha directa no observada

#### Scenario: No hay métricas TMDB

- **WHEN** las fuentes no devuelven una puntuación TMDB utilizable
- **THEN** la cabecera SHALL omitir la insignia de rating TMDB
