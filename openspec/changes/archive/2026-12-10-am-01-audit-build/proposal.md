# Proposal

## Why

El checkout inicial se recibió vacío, sin código de ArrMatey ni remotos, por lo que entonces no permitía reproducir el build ni validar las hipótesis del roadmap. Para realizar esta auditoría se añadió el repositorio oficial como `upstream` y se creó `main` como espejo local de `upstream/main`; el informe fijará el estado actual del código y las capacidades existentes antes de proponer cambios funcionales.

## What Changes

- Auditar el commit actual de `upstream/main`, la última release publicada, la licencia, los módulos, las integraciones, las pruebas y los flujos de CI.
- Ejecutar los checks Android definidos por upstream en un entorno con JDK 21 y Android SDK 37, y registrar resultados y límites de plataforma.
- Crear un informe con capacidades existentes, contratos observados, supuestos confirmados o corregidos y pasos de build reproducibles.
- Mantener `main` como espejo local de `upstream/main` y realizar el trabajo de AM-01 en una rama propia.

## Capabilities

### New Capabilities

Ninguna.

### Modified Capabilities

Ninguna. Esta tarea documenta el estado actual y no cambia comportamiento del producto; por ello declara `skip_specs: true`.

## Impact

Solo documentación y metadatos de OpenSpec en la rama `task/am-01-audit`. No modifica APIs ni comportamiento de Android/iOS. No crea el fork remoto ni configura la CI del fork.
