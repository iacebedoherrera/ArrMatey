# Proposal

## Why

Descubrir permite filtrar y ordenar resultados, pero las combinaciones no se pueden guardar como colecciones personales y se pierden al salir. Hace falta persistir listas separadas por usuario, instancia y fuente para recuperarlas y paginar sus resultados sin mezclar catálogos.

## What Changes

- Añadir listas personales con nombre, fuente de Descubrir, usuario Seerr, instancia y combinación de filtros.
- Permitir crear, editar, eliminar y reordenar listas, y conservar sus definiciones en el almacenamiento local tras reiniciar.
- Aplicar filtros avanzados a los resultados paginados de su fuente y conservar los metadatos de paginación.
- Integrar el editor y la selección de listas en la sección «Listas» de Descubrir cuando AM-19 esté integrada en `custom`.
- Posponer importación y exportación: el proyecto no define un formato estable ni permisos de intercambio.

## Capabilities

### New Capabilities

- `saved-discover-lists`: listas personales persistentes, aisladas por usuario, instancia y fuente, con filtros combinables y orden propio.

### Modified Capabilities

- Ninguna.

## Impact

El cambio afecta a modelos compartidos de Descubrir, `PreferencesStore`/DataStore, filtros y pruebas comunes. La interfaz final depende de la sección «Listas» que incorpora AM-19. AM-19 sigue sin integrarse: su PR #36 permanece abierta como borrador; AM-17 (PR #35), requisito de parte de su catálogo, también sigue abierta y su último CI consultado falló. Se implementará primero el contrato de datos, persistencia y filtrado que no depende de esas PRs.
