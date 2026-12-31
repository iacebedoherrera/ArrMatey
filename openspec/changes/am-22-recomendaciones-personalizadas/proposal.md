# Proposal

## Why

La pestaña «Para ti» solo agrupa listas generales, así que no adapta el catálogo a cada perfil Plex. AR-21 aprobó una personalización con consentimiento explícito, identidad `accountID` validada y cálculo local; esta implementación permitirá recomendaciones útiles sin exponer el historial a TMDB o Seerr.

## What Changes

- Añadir consentimiento explícito asociado a la cuenta Plex autenticada y validada.
- Leer el historial Plex filtrado por `accountID`, comprobar el aislamiento de cada página y mantener los datos solo en memoria.
- Puntuar candidatos de los catálogos generales TMDB con señales locales, deduplicar y excluir vistos, disponibles y solicitados.
- Generar explicaciones breves deterministas y usar tendencias/populares cuando falten consentimiento, identidad, historial suficiente o permisos.
- Mostrar el estado personalizado y su control de consentimiento en «Para ti».

## Capabilities

### New Capabilities

- `personalized-recommendations`: consentimiento por perfil Plex, lectura aislada del historial, ranking local, exclusiones, explicaciones y fallback privado.

### Modified Capabilities

- `unified-discovery`: la sección «Para ti» presenta recomendaciones personalizadas cuando están habilitadas y un catálogo general cuando no lo están.

## Impact

Código compartido de Plex, modelos de historial, persistencia local del consentimiento, ranking de Discover y UI Android. Se reutilizan las listas TMDB existentes a través de Seerr y las puntuaciones IMDb disponibles para películas; no se añade un proveedor ni se envían a Seerr/TMDB títulos, IDs o afinidades del historial.
