# Design

## Context

La propuesta se explica en `proposal.md` y los requisitos están en `specs/app-language/spec.md`. ArrMatey usa KMP con `shared` y Jetpack Compose en Android. El catálogo base en inglés reside en `shared/src/commonMain/moko-resources/base`. Su `strings.xml` contiene 1422 definiciones de cadenas para 1393 claves únicas, porque 29 claves aparecen dos veces. Los recursos plurales del catálogo base contienen 44 entradas de cantidad. El proyecto usa `moko-resources` 0.27.1 y `PreferencesStore` guarda las preferencias comunes en DataStore.

La aceptación de AM-05 se limita a Android. La integración y las pruebas iOS ya presentes quedan fuera de esta aceptación y pendientes de validación.

MOKO permite seleccionar el idioma en ejecución mediante `StringDesc.LocaleType.Custom("<language>")` y `StringDesc.LocaleType.System`. Las API de idioma por aplicación de Android pueden recrear la Activity. Su ruta de compatibilidad usa `AppCompatActivity` y la `MainActivity` actual extiende `ComponentActivity`. [MOKO Resources](https://github.com/icerockdev/moko-resources) y [Preferencias de idioma por aplicación de Android](https://developer.android.com/guide/topics/resources/app-languages).

## Goals / Non-Goals

**Objetivos**

- Guardar una preferencia de idioma en el código común y aplicarla al resolver recursos en Android.
- Usar el catálogo inglés como reserva, admitir el idioma del sistema y preparar la opción Español (España) para el catálogo completo de AM-06.
- Reflejar los cambios de idioma en Android conservando la navegación y el estado del formulario.
- Mantener el idioma de la interfaz separado del idioma de metadatos, los perfiles de idioma de servicios y la región de contenido.
- Validar las claves de recursos, los placeholders y las formas plurales de los catálogos.

**Fuera de alcance**

- La traducción completa de la interfaz corresponde a AM-06.
- Los idiomas solicitados a Seerr, TMDB u otros proveedores y los ajustes de los servicios se gestionan por separado.
- Los títulos dinámicos, las sinopsis, las etiquetas de servicios y los nombres de archivos descargados proceden de su fuente de datos.
- La integración usa MOKO y la Activity Android actual.

## Decisions

1. **Guardar una preferencia común `AppLanguage`.** `PreferencesStore` guarda `System`, `SpanishEs` y `English` en DataStore con los códigos `system`, `es-ES` y `en`. Los valores ausentes o inválidos se resuelven como `System`. Al resolver recursos, `System` usa el idioma del sistema y los códigos `es-ES` y `en` se traducen a `es` y `en` en MOKO. La preferencia tiene una clave independiente de los campos de idioma de metadatos y región.

2. **Aplicar el idioma en ejecución con MOKO.** El adaptador común convierte la preferencia en `StringDesc.LocaleType.System` o `Custom`. Android aplica el valor guardado antes de mostrar la interfaz. Compose observa los cambios para volver a resolver los recursos visibles conservando la navegación y el estado del formulario.

3. **Usar el catálogo `base` para English explícito.** Verificar en Android que se usa el catálogo inglés aunque el dispositivo esté configurado en español. Si MOKO requiere adaptar la resolución de `Custom("en")` en Android, la adaptación reutilizará el catálogo base.

4. **Usar el catálogo inglés como reserva para Español (España).** El modo `es-ES` se guarda y selecciona MOKO `es`. Hasta que AM-06 incorpore el catálogo completo, Android usa el catálogo inglés para los recursos sin traducción. Antes de distribuir un nuevo catálogo se comprueba la paridad de claves, placeholders y cantidades plurales.

5. **Ubicar el selector en los ajustes de Android.** `UiSettingsScreen` ofrece los tres modos y obtiene sus etiquetas del catálogo base. El selector controla los recursos visibles de la interfaz.

## Risks / Trade-offs

- Verificar en Android que MOKO resuelve English al catálogo base con el dispositivo en español.
- La lectura asíncrona de DataStore puede mostrar brevemente el idioma incorrecto. Android aplica la preferencia antes del primer renderizado y propaga los cambios desde la raíz de Compose.
- La preferencia de interfaz podría afectar por error a las solicitudes de metadatos. Las pruebas verifican la independencia del idioma, la región y los perfiles de los servicios.

## Migration Plan

La clave de idioma es opcional. Las instalaciones existentes usan `System` si falta o tiene un valor inválido. La reversión de la integración Android retira su selector y la aplicación de la preferencia al resolver los recursos. El catálogo inglés sigue siendo la reserva.

## Open Questions

Ninguna. La traducción completa del catálogo español está asignada a AM-06.
