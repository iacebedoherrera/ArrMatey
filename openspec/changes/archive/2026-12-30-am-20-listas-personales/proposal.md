# Proposal

## Why

Descubrir permite filtrar y ordenar resultados, pero las combinaciones no se pueden guardar como colecciones personales y se pierden al salir. Hace falta persistir listas separadas por usuario, instancia y fuente para recuperarlas y paginar sus resultados sin mezclar catálogos.

## What Changes

- Añadir listas personales con nombre, fuente de Descubrir, usuario Seerr, instancia y combinación de filtros.
- Permitir crear, editar, eliminar y reordenar listas, y conservar sus definiciones en el almacenamiento local tras reiniciar.
- Aplicar filtros avanzados a los resultados paginados de su fuente y conservar los metadatos de paginación.
- Integrar el editor y la selección de listas en la sección «Listas» de Descubrir, aplicando la captura guardada a la categoría paginada correspondiente.
- Posponer importación y exportación: el proyecto no define un formato estable ni permisos de intercambio.

## Capabilities

### New Capabilities

- `saved-discover-lists`: listas personales persistentes, aisladas por usuario, instancia y fuente, con filtros combinables y orden propio.

### Modified Capabilities

- Ninguna.

## Impact

El cambio afecta a modelos compartidos de Descubrir, `PreferencesStore`/DataStore, filtros, la sección «Listas» de Android y pruebas comunes y Compose. AM-19 y AM-17 ya están integradas en `custom` mediante las PR #36 y #35; la integración se desarrolla sobre esa base. La importación/exportación se deja fuera porque no existe formato ni permiso de intercambio definido.
