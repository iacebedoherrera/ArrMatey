# Tasks

El alcance de aceptación comprende Android y la lógica común que utiliza. El inventario existente de SwiftUI se conserva como referencia estática.

## 1. Inventario de internacionalización

- [x] 1.1 Crear una herramienta repetible que inventaríe recursos MOKO, plurales, placeholders y candidatos a literales visibles en Compose/SwiftUI; verificar que el resultado coincide con el árbol actual y distingue datos dinámicos de texto traducible.
- [x] 1.2 Documentar el inventario en `docs/audits/AM-05-localization-inventory.md`, incluyendo cobertura por plataforma, cadenas incrustadas y alcance que queda para AM-06; verificar que otra ejecución de la herramienta reproduce los datos documentados.

## 2. Preferencia común y resolución de recursos

- [x] 2.1 Añadir `System`, `SpanishEs` y `English` a las preferencias comunes, con valor predeterminado `System` para claves ausentes o inválidas; verificar valores predeterminados, persistencia tras recrear el store y conservación de las demás preferencias con pruebas de `PreferencesStore`.
- [x] 2.2 Implementar el adaptador común entre la preferencia y la resolución MOKO (`System`, `es`, `en`). Verificar el mapeo de los tres valores, su aplicación antes de mostrar la interfaz Android y la actualización de cadenas tras un cambio sin reiniciar la navegación.

## 3. Selector Android

- [x] 3.1 Añadir el selector Sistema / Español (España) / English a `UiSettingsScreen` y sus etiquetas al catálogo inglés; verificar selección, lectura del valor guardado y actualización inmediata con una prueba Compose que conserve el estado de navegación/formulario.

## 4. Validación iOS diferida

La tarea 4.1 queda fuera de la aceptación de AM-05. El selector existente en `UiSettingsView`, la configuración del catálogo base del bundle y las pruebas iOS de cambio, persistencia tras relanzar y actualización de la vista quedan pendientes de validación.

## 5. Integridad de recursos y regresión

- [x] 5.1 Añadir una validación de catálogos que compare claves, placeholders y cantidades plurales contra `base`; probar que detecta recursos ausentes o incompatibles y que los catálogos incompletos no se distribuyen.
- [x] 5.2 Añadir pruebas de regresión para una cadena formateada y recursos plurales existentes. Verificar en Android que English explícito conserva el texto base aunque el sistema esté en español y que una selección sin catálogo muestra inglés sin claves internas.
- [x] 5.3 Verificar que cambiar la preferencia de interfaz no altera el idioma/región de metadatos ni los perfiles de idioma de servicios; cubrirlo con una prueba de preferencias o de construcción de solicitudes.

## 6. Integración Android

- [ ] 6.1 Ejecutar las pruebas comunes y Android (`:shared:testAndroidHostTest` y `:composeApp:testDebugUnitTest`) y ensamblar el APK Debug (`:composeApp:assembleDebug`). Verificar en Android los tres modos, la persistencia, los plurales y placeholders, la ausencia de regresiones y las evidencias de las pantallas de ajustes.

Android CI ejecutó las tres tareas para el head `f5ec618a`, aprobó 526 pruebas y publicó el APK Debug. La prueba Compose aporta evidencia funcional de Ajustes y del valor escrito en disco. Queda pendiente comprobar en Ajustes que se conserva el idioma elegido después de cerrar y volver a abrir la aplicación Android. [Evidencia de la ejecución 49535177603](../../../docs/audits/AM-05-localization-inventory.md#evidencia-android-para-61).

Se añadió `scripts/android_language_relaunch_test.py` al job Android: instala el APK, selecciona Español (España) en Ajustes, ejecuta `am force-stop`, verifica que el proceso anterior terminó, vuelve a iniciar la app y comprueba la selección sin cambiarla. El job conserva capturas de Ajustes, jerarquía accesible y un informe JSON con el SHA y el run de CI. Las tres pruebas auxiliares locales de lectura de la semántica Compose pasan, pero no sustituyen el relanzamiento. Esta evidencia todavía no se ha producido: el emulador local no pudo arrancar porque requería 7372.8 MB para la partición de datos y el worktree solo tenía 4225.4 MB disponibles. La tarea 6.1 permanece pendiente hasta que un run Android real complete esa prueba.

En el [run 49556717463](https://github.com/iacebedoherrera/ArrMatey/actions/runs/49556717463), las pruebas, el lint y el APK Debug terminaron correctamente, pero el paso del relanzamiento falló antes de ejecutar el script. En los logs, `android-emulator-runner` deshabilitó la aceleración de hardware en Linux y lanzó el emulador con `-accel off`; el emulador 37.3.10 terminó con `Software CPU emulation (-accel off) is not supported` y pidió `ANDROID_I_WANT_MY_TCG=yes`. ADB reportó `device 'emulator-5554' not found` durante el timeout de 600 segundos. El paso conserva API 35, `pixel_2` y el mismo script, y ahora habilita TCG mediante `ANDROID_I_WANT_MY_TCG`. La tarea 6.1 sigue pendiente hasta que una nueva ejecución Android complete el cierre del proceso, inicie uno nuevo y verifique la preferencia persistida.
