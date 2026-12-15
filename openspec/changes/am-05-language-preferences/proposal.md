# Proposal

## Why

ArrMatey ya centraliza la mayoría de sus cadenas en recursos `moko-resources`, pero solo tiene el catálogo base en inglés y no ofrece una preferencia de idioma de la aplicación. AM-05 incorpora esa preferencia en Android antes de traducir la interfaz en AM-06, preservando el comportamiento actual y manteniendo el idioma de la interfaz separado del idioma de metadatos y de la región.

## What Changes

- Ofrecer en Android las opciones Sistema, Español (España) e English para el idioma de interfaz.
- Persistir la opción en las preferencias comunes de KMP y aplicarla en Android al resolver las cadenas y plurales de `moko-resources`. Las instalaciones existentes sin preferencia usarán Sistema.
- Mantener el inglés como idioma explícito aunque el idioma del sistema sea otro; permitir seleccionar Español (España) sin afirmar que AM-05 traduce toda la interfaz.
- Inventariar las cadenas y recursos actuales, incluidos literales de interfaz, plurales y placeholders, y dejar preparada la convención de catálogos para que AM-06 aporte la traducción completa.
- Probar en Android la persistencia, el cambio y la restauración del idioma y el formateo de plurales y placeholders con los recursos existentes.

La aceptación de AM-05 se limita a Android. La implementación y las pruebas iOS existentes quedan fuera de esta aceptación y su validación se difiere. La traducción completa de navegación, ajustes, filtros, calendario, estados, errores, accesibilidad y confirmaciones queda en AM-06.

## Capabilities

### New Capabilities

- `app-language`: selección y persistencia del idioma de la interfaz en Android, su aplicación a recursos KMP y su independencia respecto a metadatos y región.

### Modified Capabilities

Ninguna.

## Impact

El alcance incluye `shared` (preferencias comunes y recursos), los ajustes Compose de Android y las pruebas de preferencias, recursos e interfaz que se ejecutan en Android. El cambio usa `moko-resources` 0.27.1 y el catálogo inglés existente en `base`. Sonarr, Radarr y los proveedores de metadatos siguen usando sus propias preferencias de idioma.
