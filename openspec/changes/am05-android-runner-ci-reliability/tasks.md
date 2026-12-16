# Tasks

## 1. Prueba instrumentada de persistencia Android

- [ ] 1.1 Sustituir `uiautomator dump` por dos fases Compose instrumentadas sobre `MainActivity`: seleccionar Español y comprobarlo sin modificar preferencias en una nueva ejecución; coordinar desde Python el `force-stop` real, comprobar la desaparición del proceso y comparar PID/tiempo de inicio, conservando evidencia y ampliando las pruebas del coordinador.
- [ ] 1.2 Compilar e instalar el APK de pruebas instrumentadas en CI y guardar las evidencias de ambas fases en el artefacto del run.

## 2. Runner reproducible y compatible con zizmor

- [x] 2.1 Incorporar el código de la acción del pin registrado, su licencia y procedencia, junto con un bootstrap que instale dependencias desde el lockfile en el directorio real de la acción y propague fallos; verificar la carga de `@actions/core` y que la acción conserve todos sus inputs y valores predeterminados.
- [ ] 2.2 Actualizar el workflow para preparar Node 24, invocar la acción propia mediante `$/`, conservar TCG y esperar los servicios `input` y `accessibility`, y registrar en la evidencia el SHA de origen; verificar que `zizmor` no informe `self-repository` ni se haya suprimido ninguna regla.

## 3. Validación de integración

- [ ] 3.1 Ejecutar los checks de Android y seguridad en el SHA publicado; comprobar que `Lint, Test, and Build Android`, `Android Status Check` y `zizmor` terminan correctamente.
- [ ] 3.2 Verificar en el artefacto del mismo SHA la selección de Español, la terminación del proceso previo y la preferencia conservada tras abrir un proceso nuevo; conservar la evidencia enlazada al run antes de completar la aceptación 6.1 de AM-05.
