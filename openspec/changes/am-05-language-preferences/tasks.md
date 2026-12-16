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

- [x] 6.1 Ejecutar las pruebas comunes y Android (`:shared:testAndroidHostTest` y `:composeApp:testDebugUnitTest`) y ensamblar el APK Debug (`:composeApp:assembleDebug`). Verificar en Android los tres modos, la persistencia, los plurales y placeholders, la ausencia de regresiones y las evidencias de las pantallas de ajustes.

La CI del run [49535177603](https://github.com/iacebedoherrera/ArrMatey/actions/runs/49535177603) aprobó 526 pruebas, lint y APK Debug en el head `f5ec618a`. `AppLanguageComposeTest` cubre el selector y los tres modos; las pruebas comunes cubren persistencia del store, plurales, placeholders y separación del idioma de metadatos. [Evidencia detallada](../../../docs/audits/AM-05-localization-inventory.md#evidencia-android-para-61).

Se intentó añadir una prueba de relanzamiento con emulador, pero sus ejecuciones no completaron de forma fiable el arranque de Android. Se descartó ese runner y su infraestructura, manteniendo la compilación, lint, pruebas unitarias, validación de catálogos y publicación del APK en CI.

### Evidencia manual del propietario (2026-12-16)

El propietario instaló en su POCO el APK Debug publicado por el [run 49852380559](https://github.com/iacebedoherrera/ArrMatey/actions/runs/49852380559), eligió un idioma, cerró la aplicación y la abrió de nuevo. Confirmó que la selección seguía guardada. El build, lint, pruebas y APK de ese run terminaron correctamente; falló únicamente el proceso de arranque del emulador, antes de verificar la interfaz. Esta comprobación física satisface el criterio de persistencia tras relanzar.

Al seleccionar Español (España), parte de la interfaz sigue en inglés porque AM-05 aún no distribuye un catálogo español completo. La traducción de navegación, ajustes, filtros, calendario, estados, errores y accesibilidad corresponde a AM-06.
