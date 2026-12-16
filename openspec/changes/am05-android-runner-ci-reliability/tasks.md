# Tasks

## 1. Volcado de jerarquía Android

- [x] 1.1 Cambiar el archivo UI a `/data/local/tmp`, eliminar volcados anteriores y distinguir errores de escritura/lectura de XML inválido; ampliar las pruebas unitarias para comprobar ruta, limpieza y diagnóstico, y ejecutar las pruebas Python del relanzamiento.

## 2. Runner reproducible y compatible con zizmor

- [x] 2.1 Incorporar el código de la acción del pin registrado, su licencia y procedencia, junto con un bootstrap que instale dependencias desde el lockfile en el directorio real de la acción y propague fallos; verificar la carga de `@actions/core` y que la acción conserve todos sus inputs y valores predeterminados.
- [ ] 2.2 Actualizar el workflow para preparar Node 24, invocar la acción propia mediante `$/`, conservar TCG y esperar los servicios `input` y `accessibility`, y registrar en la evidencia el SHA de origen; verificar que `zizmor` ya no informe `self-repository` ni se haya suprimido ninguna regla.

## 3. Validación de integración

- [ ] 3.1 Ejecutar los checks de Android y seguridad en el SHA publicado; comprobar que `Lint, Test, and Build Android`, `Android Status Check` y `zizmor` terminan correctamente.
- [ ] 3.2 Verificar en el artefacto del mismo SHA la selección de Español, la terminación del proceso previo y la preferencia conservada tras abrir un proceso nuevo; conservar la evidencia enlazada al run antes de completar la aceptación 6.1 de AM-05.
