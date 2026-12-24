# Tasks

## Estado actualizado (2026-12-16)

La estrategia de relanzamiento por emulador queda sustituida por la validación manual del propietario en un POCO, registrada en `openspec/changes/archive/2026-12-24-am-05-language-preferences/tasks.md` y `docs/audits/AM-05-localization-inventory.md`. El runner se retiró de Android CI; se conservan la compilación, lint, pruebas unitarias, validación de catálogos, artefacto APK y `zizmor`. Las tareas incompletas de este cambio conservan sus casillas sin marcar y no se consideran satisfechas. El cambio se archivó el 2026-12-24 por solicitud expresa del usuario; el archivado no declara completada su aceptación.

## 1. Prueba instrumentada de persistencia Android

- [ ] 1.1 Sustituir `uiautomator dump` por dos fases Compose instrumentadas sobre `MainActivity`: seleccionar Español y comprobarlo sin modificar preferencias en una nueva ejecución; coordinar desde Python el `force-stop` real, comprobar la desaparición del proceso y comparar PID/tiempo de inicio, conservando evidencia y ampliando las pruebas del coordinador.
- [ ] 1.2 Compilar e instalar el APK de pruebas instrumentadas en CI y guardar las evidencias de ambas fases en el artefacto del run.

## 2. Runner reproducible y compatible con zizmor

- [x] 2.1 Incorporar el código de la acción del pin registrado, su licencia y procedencia, junto con un bootstrap que instale dependencias desde el lockfile en el directorio real de la acción y propague fallos; verificar la carga de `@actions/core` y que la acción conserve todos sus inputs y valores predeterminados.
- [ ] 2.2 Actualizar el workflow para preparar Node 24, invocar la acción propia mediante `$/`, conservar TCG y esperar los servicios `input` y `accessibility`, y registrar en la evidencia el SHA de origen; verificar que `zizmor` no informe `self-repository` ni se haya suprimido ninguna regla.

## 3. Validación de integración

- [ ] 3.1 Ejecutar los checks de Android y seguridad en el SHA publicado; comprobar que `Lint, Test, and Build Android`, `Android Status Check` y `zizmor` terminan correctamente.
- [ ] 3.2 Verificar en el artefacto del mismo SHA la selección de Español, la terminación del proceso previo y la preferencia conservada tras abrir un proceso nuevo; conservar la evidencia enlazada al run antes de completar la aceptación 6.1 de AM-05.
