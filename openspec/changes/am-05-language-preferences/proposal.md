# Proposal

## Why

ArrMatey ya centraliza la mayoría de sus cadenas en recursos `moko-resources`, pero solo tiene el catálogo base en inglés y no ofrece una preferencia de idioma de la aplicación. AM-05 debe añadir esa base antes de traducir la interfaz en AM-06, preservando el comportamiento actual y manteniendo el idioma de la interfaz separado del idioma de metadatos y de la región.

## What Changes

- Añadir una preferencia de idioma de interfaz con las opciones Sistema, Español (España) e English, compartida entre Android e iOS.
- Persistir la opción en las preferencias comunes de KMP y aplicarla al resolver las cadenas y plurales de `moko-resources`; la opción inicial será Sistema para no cambiar instalaciones existentes.
- Mantener el inglés como idioma explícito aunque el idioma del sistema sea otro; permitir seleccionar Español (España) sin afirmar que AM-05 traduce toda la interfaz.
- Inventariar las cadenas y recursos actuales, incluidos literales de interfaz, plurales y placeholders, y dejar preparada la convención de catálogos para que AM-06 aporte la traducción completa.
- Probar persistencia, cambio y restauración del idioma, y el formateo de plurales/placeholders con los recursos existentes.

La traducción completa de navegación, ajustes, filtros, calendario, estados, errores, accesibilidad y confirmaciones queda en AM-06.

## Capabilities

### New Capabilities

- `app-language`: selección y persistencia del idioma de la interfaz, su aplicación a recursos KMP y su independencia respecto a metadatos y región.

### Modified Capabilities

Ninguna.

## Impact

Se verán afectados `shared` (preferencias comunes y recursos), los ajustes Compose de Android, los ajustes SwiftUI de iOS, la configuración de localización de ambas plataformas y las pruebas de preferencias/recursos. El cambio parte de `moko-resources` 0.27.1 y conserva el catálogo inglés existente en `base`; no modifica las preferencias de idioma de Sonarr/Radarr ni el idioma solicitado a proveedores de metadatos.
