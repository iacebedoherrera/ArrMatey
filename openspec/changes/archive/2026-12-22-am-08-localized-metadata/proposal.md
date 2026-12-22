# Proposal

## Why

ArrMatey ya obtiene metadatos de Seerr, pero sus consultas no siguen el idioma de interfaz elegido en Ajustes y la caché de detalles no distingue tipo de contenido ni idioma. Los metadatos deben seguir la misma preferencia visible para la persona usuaria, conservar las fuentes originales y evitar atribuir un idioma que Seerr no confirma.

## What Changes

- Resolver el locale de metadatos desde el idioma de interfaz configurado: `es-ES` para Español (España), `en-US` para English y el idioma efectivo de la interfaz cuando se elige System.
- Mantener separado el locale de presentación de cualquier filtro de idioma original.
- Aislar las entradas en caché por instancia, tipo e ID TMDB, temporada cuando corresponda e idioma solicitado.
- Invalidar detalles y temporadas cacheados al cambiar el locale, actualizar los detalles abiertos y volver a cargar las categorías de Discover y sus géneros.
- Mantener visibles las secciones de Discover si una petición falla, con una acción para reintentar la carga.
- Definir fallback por campo para traducciones ausentes, errores, timeout y falta de red; conservar los datos de Arr/servidores y no escribir metadatos en Radarr o Sonarr.
- Mantener sincronizados los metadatos y la preferencia del idioma de interfaz, sin cambiar el país usado para certificaciones.
- Cubrir respuestas localizadas, campos vacíos y el fallback de sinopsis sin procedencia lingüística verificable.

## Capabilities

### New Capabilities

- `localized-metadata`: obtención, caché y presentación de metadatos de películas, series y episodios con locale explícito y fallback seguro.

### Modified Capabilities

<!-- El selector de idioma conserva su contrato actual; esta capacidad consume la preferencia que ya expone. -->

## Impact

Código compartido KMP de cliente Seerr, repositorio, modelos y detalles unificados; consultas de Discover/búsqueda/temporadas; pruebas compartidas Android/iOS. No se añade un proveedor TMDB directo, credenciales nuevas ni escrituras hacia Radarr/Sonarr.
