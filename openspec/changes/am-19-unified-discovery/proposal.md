# Proposal

## Why

Descubrir ya ofrece categorías, filtros y fichas, pero la navegación y la disponibilidad de las fuentes no se presentan como una experiencia coherente. AM-19 reúne la exploración de películas y series con fichas reutilizables y solicitudes protegidas contra duplicados; la sección Listas depende del catálogo de AM-17, cuya PR aún no está integrada en `custom`.

## What Changes

- Organizar Descubrir en Para ti, Películas, Series y Listas, reutilizando las listas, filtros y navegación existentes.
- Abrir los resultados en la ficha unificada con póster, sinopsis, puntuaciones disponibles y estado de Plex, Arr y Seerr.
- Mostrar la procedencia de cada catálogo y mantener las secciones utilizables cuando una fuente opcional falla o no está configurada.
- Evitar que una película o serie disponible, pendiente o con una solicitud en curso pueda generar una solicitud duplicada.
- Completar la conexión de Listas con el catálogo de AM-17 únicamente cuando su PR esté integrada; hasta entonces ese criterio queda bloqueado.

## Capabilities

### New Capabilities

- `unified-discovery`: navegación por secciones de descubrimiento y apertura de fichas con procedencia, disponibilidad y solicitud segura.

### Modified Capabilities

Ninguna.

## Impact

Cambios en Compose para Descubrir y su navegación, en el ViewModel/modelo compartido de descubrimiento y en la coordinación con las fichas y servicios Seerr, Arr y Plex. Se añadirán pruebas de UI e integración para filtros, fichas, disponibilidad, fallos de proveedor y solicitudes. IMDb y el ranking oficial se integrarán solo si sus proveedores ya están disponibles en `custom`.
