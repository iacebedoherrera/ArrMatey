# Proposal

## Why

ArrMatey ya permite elegir Español (España), pero no incluye un catálogo español completo y mantiene textos visibles en inglés. Este cambio completa el requisito R01 con una traducción coherente de la interfaz y una validación que impide publicar recursos incompletos.

## What Changes

- Añadir a MOKO un catálogo `es` completo para las cadenas y plurales de la interfaz, conservando claves, placeholders y formatos.
- Sustituir por recursos compartidos los literales visibles que sigan escritos directamente en Compose o SwiftUI; conservar nombres de productos, datos del usuario y contenido procedente de servicios externos.
- Aplicar la preferencia de idioma de la aplicación a los meses, fechas y horas formateados por código.
- Documentar la cobertura de pantallas y recursos, y validar la integridad del catálogo español junto con pruebas de idioma, placeholders y plurales.

## Capabilities

### New Capabilities

- `interface-localization`: catálogo completo en español de España y resolución coherente de textos visibles en la interfaz.

### Modified Capabilities

Ninguna.

## Impact

El cambio afecta a los recursos MOKO de `shared`, a literales visibles en `composeApp` e `iosApp`, al inventario de localización, a la validación de recursos y a pruebas Android/comunes. Mantiene el catálogo inglés como base y la preferencia de idioma de interfaz separada del idioma de metadatos y de los servicios.
