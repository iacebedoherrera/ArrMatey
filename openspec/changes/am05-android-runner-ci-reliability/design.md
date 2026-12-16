# Design

## Context

El workflow obtiene `soloturn/android-emulator-runner` en un checkout temporal fijado a un commit, instala sus dependencias y después lo carga con una ruta relativa. El código de la acción depende de `@actions/core`; una referencia remota directa al pin no es ejecutable tal cual porque el repositorio no incluye `node_modules`. El script de aceptación usa `uiautomator dump` y lee su XML desde almacenamiento emulado externo.

## Goals / Non-Goals

**Goals:**

- Mantener la comprobación real que selecciona Español, detiene el proceso y comprueba la preferencia después de abrirlo de nuevo.
- Evitar que el volcado UI dependa del montaje de `/sdcard` y distinguir errores de transporte de XML inválido.
- Hacer que la acción usada por el workflow forme parte del commit del workflow y conserve procedencia, pin y dependencias reproducibles.

**Non-Goals:**

- Cambiar la funcionalidad de idioma de la aplicación o reducir las aserciones del relanzamiento.
- Desactivar TCG, la espera de `InputManagerService`, el check de `zizmor` o la CI iOS.
- Marcar OpenSpec 6.1 como completada antes de que exista evidencia del proceso nuevo.

## Decisions

1. **Guardar el XML en `/data/local/tmp`.** Es almacenamiento temporal interno al emulador y evita depender del montaje de almacenamiento compartido usado por `/sdcard`. El script elimina el archivo anterior antes de cada volcado, comprueba los resultados de `uiautomator dump` y `cat`, y no parsea ni acepta respuestas de error como jerarquías válidas. Se conserva el timeout y la condición de éxito existentes. Se descarta suprimir el test porque dejaría sin comprobar el escenario de persistencia tras reiniciar.

2. **Versionar una copia de la acción en el repositorio.** Incorporar el código y los manifiestos de producción del pin `ab495a9b42f2af30f5222bd978136f9b0a85b68a`, conservar su licencia y registrar procedencia. Cambiar solo el entrypoint a un bootstrap que instala mediante `npm ci --omit=dev` usando el lockfile desde el directorio real de la acción y luego carga `lib/main.js`. El workflow prepara Node 24 con una acción fijada por SHA y carga la acción versionada mediante `uses: $/.github/actions/am05-emulator-runner`.

   La referencia `$/...` no debe apuntar al checkout temporal: esa sintaxis resuelve la acción del repositorio en el commit del workflow, mientras que la ruta relativa actual depende del estado mutable del workspace. La acción empaquetada directamente por SHA sería otra opción, pero no está disponible en el pin existente porque carece de dependencias instaladas o bundle ejecutable.

3. **Conservar inputs y condiciones del runner.** Mantener API 35, perfil, opciones del emulador, TCG, espera del servicio de entrada y argumentos de una sola línea. La evidencia identificará tanto el commit de ArrMatey que incluye la acción como el SHA del runner de origen.

## Risks / Trade-offs

- [La instalación del runner falla por red o por incompatibilidad de Node] → Preparar Node 24, usar exclusivamente el lockfile y hacer que el bootstrap propague el código de salida; cubrir la resolución de dependencias con una prueba de arranque controlada.
- [El emulador presenta otro fallo después de corregir `/sdcard`] → Conservar diagnósticos de ADB, logcat, captura y jerarquía; no aceptar como éxito una salida vacía o inválida.
- [La copia local del runner diverge de upstream] → Registrar URL, SHA y licencia; futuras actualizaciones deben revisar el diff y renovar explícitamente el pin documentado.

## Migration Plan

1. Añadir la acción versionada y el bootstrap; cambiar el workflow a la referencia de repositorio propio.
2. Mover el XML UI y añadir pruebas de limpieza y errores.
3. Ejecutar validaciones locales de helper, bootstrap y `zizmor`; después publicar el commit en la rama de la PR y esperar ambos workflows.
4. Revertir el commit si el runner versionado no puede iniciar de forma reproducible. Mantener OpenSpec 6.1 pendiente hasta que un run de la cabeza final pruebe selección, parada y reapertura.
