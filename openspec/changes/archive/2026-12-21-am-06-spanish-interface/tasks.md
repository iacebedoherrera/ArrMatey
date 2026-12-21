# Tasks

## 1. Catálogo español

- [x] 1.1 Añadir las traducciones españolas de las 1.483 claves únicas de `base/strings.xml` y de sus 23 recursos plurales; verificar que `python3 scripts/validate_localization_catalogs.py` no encuentra claves, placeholders, plurales ni duplicados incompatibles.
- [x] 1.2 Añadir pruebas AndroidHost que comprueben traducciones representativas, valores interpolados y formas singular/plural con Español (España); verificar con la tarea Gradle :shared:testAndroidHostTest.

## 2. Cobertura de pantallas

- [x] 2.1 Revisar los candidatos del inventario y migrar los textos visibles propios de Compose a recursos MOKO; verificar que navegación, ajustes, filtros, calendario, estados, errores y descripciones accesibles usan recursos.
- [x] 2.2 Revisar los candidatos de SwiftUI y migrar los textos visibles propios a recursos compartidos; verificar que nombres de productos y contenido externo siguen intactos y que los literales heurísticos restantes corresponden a datos, ejemplos o símbolos.
- [x] 2.3 Actualizar la documentación de cobertura y regenerar `docs/audits/AM-05-localization-inventory.md`; verificar que el informe registra el catálogo español completo y los literales restantes revisados.

## 3. Integración y aceptación

- [x] 3.1 Verificar cambio de idioma sin perder navegación ni valores de formulario mediante pruebas Compose y recursos comunes.
- [x] 3.2 Ejecutar validadores, pruebas Android y empaquetado Debug; entregar el APK para instalarlo en un dispositivo físico y comprobar English, Español (España) y Sistema.
- [x] 3.3 En un dispositivo físico, capturar los flujos principales en español y comprobar persistencia tras cerrar y volver a abrir la aplicación; adjuntar la evidencia al ticket.

Confirmación del usuario del 2026-12-21: las comprobaciones 3.2 y 3.3 se han verificado en el dispositivo.

## Workflow follow-up

- Archivar el cambio OpenSpec después de que se satisfagan los criterios y se registre la evidencia de validación física.
