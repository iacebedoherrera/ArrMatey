# Tasks

## 1. Auditoría del upstream

- [x] 1.1 Fijar `upstream/main` en la rama sincronizada local `main` y verificar el commit base.
- [x] 1.2 Revisar documentación, licencia, módulos, recursos, integraciones y contratos actuales; registrar la matriz R01–R10 en el informe de AM-01.

## 2. Build y pruebas

- [x] 2.1 Revisar los workflows Android/iOS y fijar los comandos de CI y sus requisitos.
- [x] 2.2 Ejecutar los checks Android de CI con JDK 21 y Android SDK 37; investigar fallos y registrar resultados y artefactos.

## 3. Evidencia y cierre

- [x] 3.1 Crear y revisar `docs/audits/AM-01.md` con commit/tag, matriz de capacidades, contratos, supuestos, resultados y pasos reproducibles.
- [ ] 3.2 Registrar decisión, resultados y enlaces de evidencia en la ficha AM-01 de Notion y confirmar la lectura de vuelta.
  - Bloqueo actualizado el 10-12-2026: el usuario cambió manualmente el estado a `En curso` y la lectura lo confirmó. La llamada de escritura `update_content` fue rechazada (`user rejected MCP tool call`); la lectura posterior confirmó que `Evidencia / PR` sigue vacío y no se guardaron las evidencias ni las casillas de aceptación. Mantener 3.2 pendiente hasta poder escribirlas y leerlas de vuelta.
- [x] 3.3 Validar el cambio OpenSpec y el diff; confirmar que `main` sigue alineada con `upstream/main`.
