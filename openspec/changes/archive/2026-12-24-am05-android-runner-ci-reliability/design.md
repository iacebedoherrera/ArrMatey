# Design

> **Decisión actualizada (2026-12-16):** el camino de aceptación mediante emulador descrito en este diseño queda sustituido por una prueba manual en dispositivo físico. El propietario instaló en su POCO el APK Debug del run `49852380559`, eligió un idioma, cerró la aplicación y confirmó que la selección seguía guardada al volver a abrirla. La integración de emulador y su runner dedicado se retiraron de Android CI; se mantienen build, lint, pruebas unitarias, validación de catálogos, APK y `zizmor`. Esta decisión supersede los objetivos y pasos de migración del runner de este diseño. El cambio no se archiva porque conserva tareas originales sin completar; sus artefactos quedan como historial de la vía descartada.

## Context

El workflow obtiene `soloturn/android-emulator-runner` en un checkout temporal fijado a un commit, instala sus dependencias y después lo carga con una ruta relativa. El código de la acción depende de `@actions/core`; una referencia remota directa al pin no es ejecutable tal cual porque el repositorio no incluye `node_modules`. El test de aceptación original navegaba por la interfaz real con `uiautomator dump` y leía su XML desde el emulador: `/sdcard` falló por el montaje y el volcado comprimido en `/data/local/tmp` acabó con exit 137, aun después de esperar a que el servicio de accesibilidad estuviera disponible.

## Goals / Non-Goals

**Goals:**

- Mantener la comprobación real que selecciona Español, detiene un proceso de ArrMatey y comprueba la preferencia al iniciar otro proceso.
- Evitar que la aceptación dependa del volcado completo del árbol de accesibilidad.
- Hacer que la acción usada por el workflow forme parte del commit del workflow y conserve procedencia, pin y dependencias reproducibles.

**Non-Goals:**

- Cambiar la funcionalidad de idioma de la aplicación o reducir las aserciones del relanzamiento.
- Desactivar TCG, el check de `zizmor` o la CI iOS.
- Marcar OpenSpec 6.1 como completada antes de que exista evidencia del proceso nuevo.

## Decisions

1. **Probar la interfaz real con semántica Compose instrumentada.** Añadir dos métodos filtrables bajo `composeApp/src/androidTest`: uno abre `MainActivity`, supera el onboarding si aparece, navega a los ajustes de interfaz, selecciona Español y escribe evidencia; el otro abre la misma actividad en un arranque nuevo y solo lee y verifica el valor guardado. Ninguno construye XML ni invoca `uiautomator dump`. El test no ejecuta `force-stop` desde instrumentation: el coordinador Python ejecuta y verifica ese comando fuera del test, compara PID y tiempo de inicio y después lanza la fase de lectura.

   El coordinador exige el resultado JUnit satisfactorio de ambas fases, identidad de proceso válida y etiquetas/valor Español en la evidencia. La segunda fase no puede limpiar ni modificar preferencias; de otro modo invalidaría la prueba de persistencia. El APK instrumentado se compila junto al APK Debug y se instala en el mismo emulador.

2. **Versionar una copia de la acción en el repositorio.** Incorporar el código y los manifiestos de producción del pin `ab495a9b42f2af30f5222bd978136f9b0a85b68a`, conservar su licencia y registrar procedencia. Mantener la espera existente por `input` y esperar también por `accessibility` antes de ejecutar la prueba. Usar un bootstrap que instala mediante `npm ci --omit=dev` con el lockfile en el directorio real de la acción y luego carga `lib/main.js`. El workflow prepara Node 24 con una acción fijada por SHA y carga la acción versionada mediante `uses: $/.github/actions/am05-emulator-runner`.

   La referencia `$/...` resuelve la acción del repositorio en el commit del workflow, mientras que la ruta relativa anterior dependía del estado mutable del workspace. La acción empaquetada directamente por SHA sería otra opción, pero no está disponible en el pin existente porque carece de dependencias instaladas o bundle ejecutable.

3. **Conservar inputs y condiciones del runner.** Mantener API 35, perfil, opciones del emulador, TCG, espera de `input` y `accessibility`, y los argumentos de evidencia. La evidencia identificará tanto el commit de ArrMatey que incluye la acción como el SHA del runner de origen.

## Risks / Trade-offs

- [Instrumentation informa éxito sin que el método JUnit esperado se haya ejecutado] → Exigir el nombre de fase, estado JUnit satisfactorio y código final de instrumentation; validar el JSON de fase generado por la actividad real.
- [La instrumentación termina el proceso antes de que el coordinador pueda verificar su cierre] → Abrir la aplicación fuera de instrumentation antes de `force-stop`; registrar desde la segunda fase el PID y el tiempo de inicio del nuevo proceso.
- [La fase posterior oculta una preferencia no persistida] → No inicializar, limpiar ni escribir el idioma en `verifyPersistedSpanish`; solo navegar y comprobar el valor visible.
- [La copia local del runner diverge de upstream] → Registrar URL, SHA y licencia; futuras actualizaciones deben revisar el diff y renovar explícitamente el pin documentado.

## Migration Plan

1. Añadir la acción versionada y el bootstrap; cambiar el workflow a la referencia de repositorio propio.
2. Incorporar el APK de pruebas instrumentadas y coordinar las fases de selección, parada y lectura desde Python; eliminar el volcado XML.
3. Ejecutar validaciones locales de helper, build instrumentado, bootstrap y `zizmor`; publicar el commit de la PR y esperar ambos workflows.
4. Conservar evidencia del SHA final con selección, proceso detenido y preferencia verificada en proceso nuevo. Mantener OpenSpec 6.1 pendiente hasta producirla.
