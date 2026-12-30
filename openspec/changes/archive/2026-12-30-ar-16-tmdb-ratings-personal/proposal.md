# Proposal

## Why

AR-15 dejó fuera del producto los rankings exactos de IMDb y prohibió contactar o contratar una licencia de IMDb. El usuario ha autorizado retomar AR-16 con TMDB para su versión personal y no comercial. TMDB permite localizar obras por IMDb ID, pero el resultado debe quedar atribuido a TMDB y no confundirse con una puntuación de IMDb.

## What Changes

- Añadir una credencial TMDB personal, configurable en la aplicación, y consultar el endpoint oficial de búsqueda por identificador externo con `external_source=imdb_id`.
- Mostrar puntuación media TMDB, número de votos y fecha local de consulta; omitir valores ausentes y conservar una coincidencia solo cuando haya exactamente un resultado del tipo de medio esperado.
- Reutilizar resultados en memoria durante 24 horas y volver a consultar tras caducar la caché. No persistir ni exportar resultados TMDB como dataset.
- Retirar de las insignias de detalles las puntuaciones de IMDb y distinguir el proveedor TMDB en Android e iOS.
- Añadir la atribución y el aviso legal exigidos por TMDB en la sección About/Credits.

## Capabilities

### New Capabilities

- tmdb-personal-ratings: consulta por IMDb ID, selección inequívoca por tipo, métricas TMDB, caché temporal, faltantes y atribución.

### Modified Capabilities

- unified-media-details: presentar rating TMDB, votos y fecha de consulta en la cabecera de detalles.
- interface-localization: añadir textos localizados para la credencial, votos, fecha de consulta y atribución TMDB.

## Impact

El cambio afecta `shared` (cliente, caché, preferencias, caso de uso y pruebas), las cabeceras Android/iOS, recursos localizados y documentación OpenSpec. Requiere que el usuario introduzca su propio TMDB API Read Access Token. No añade claves al repositorio, no consulta IMDb y no descarga ni redistribuye datasets.
