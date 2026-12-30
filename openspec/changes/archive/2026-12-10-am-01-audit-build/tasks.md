# Tasks

## 1. Auditoría del upstream

- [x] 1.1 Fijar `upstream/main` en la rama sincronizada local `main` y verificar el commit base.
- [x] 1.2 Revisar documentación, licencia, módulos, recursos, integraciones y contratos actuales; registrar la matriz R01–R10 en el informe de AM-01.

## 2. Build y pruebas

- [x] 2.1 Revisar los workflows Android/iOS y fijar los comandos de CI y sus requisitos.
- [x] 2.2 Ejecutar los checks Android de CI con JDK 21 y Android SDK 37; investigar fallos y registrar resultados y artefactos.

## 3. Evidencia y cierre

- [x] 3.1 Crear y revisar `docs/audits/AM-01.md` con commit/tag, matriz de capacidades, contratos, supuestos, resultados y pasos reproducibles.
- [x] 3.2 Cerrar el estado de AM-01 en Notion y confirmar la lectura de vuelta.
  - Lectura verificada el 10-12-2026: Notion confirma `Estado = Hecho`, los cuatro criterios marcados y el commit `4bb7d15f964dc48d6a8c09a35c47a5e77d6bf396` en el contenido de la ficha. El usuario indicó que el commit es suficiente y no hace falta ampliar el detalle; `Evidencia / PR` permanece vacío.
- [x] 3.3 Validar el cambio OpenSpec y el diff; confirmar que `main` sigue alineada con `upstream/main`.
