# Design

## Context

La preferencia `AppLanguage.SpanishEs` y la resolución MOKO ya están integradas en `custom`. El catálogo base en `shared/src/commonMain/moko-resources/base` contiene 1.483 claves de cadena únicas y 23 recursos plurales; el catálogo `es` conserva la misma cobertura. La auditoría AM-05 también enumera literales de Compose y SwiftUI, incluidos falsos positivos que requieren revisión manual.

## Goals / Non-Goals

**Goals:**

- Proporcionar el catálogo `es` consumido por la preferencia actual sin cambiar la API ni el formato de almacenamiento.
- Llevar a recursos compartidos todos los textos propios visibles identificados en Android y iOS, incluidos errores, acciones y descripciones accesibles.
- Formatear los nombres de mes, las fechas y las horas visibles con el idioma de la aplicación cuando el usuario elija un idioma explícito.
- Mantener intactos el catálogo inglés, los nombres de productos y el contenido dinámico de servicios conectados.
- Validar cobertura, placeholders, plurales y traducciones con recursos comunes y pruebas Android.

**Non-Goals:**

- Traducir títulos, sinopsis, nombres de usuario, nombres de archivos ni otros datos de servicios; pertenecen al idioma de contenido.
- Cambiar la preferencia de idioma, sus valores almacenados o la política de fallback ya existente.
- Traducir notas históricas de versión que se muestran como documentos de release.

## Decisions

1. **Usar el catálogo MOKO `es` compartido.** La preferencia existente selecciona el código `es`, por lo que `shared/src/commonMain/moko-resources/es/strings.xml` y `plurals.xml` permiten resolver el idioma de la interfaz sin introducir otra biblioteca ni duplicar recursos Android. Se conserva `base` como catálogo inglés y fallback.
2. **Conservar identidad y formato de recursos.** Cada nombre de clave aparece una sola vez en el catálogo español. Los textos con formato mantienen la firma de placeholders de `base`; los plurales mantienen `one` y `other`. Para los 27 nombres duplicados que siguen en el catálogo base se mantiene una traducción canónica única, ya que el validador no admite duplicados en catálogos localizados.
3. **Revisar antes de migrar literales de interfaz.** Se usa el inventario como lista de candidatos; se conservan nombres de clases, datos, identificadores y valores de servicios, y los textos visibles se expresan mediante recursos MOKO compartidos. No se convierte el inventario con reemplazos globales porque su clasificación es heurística.
4. **Validar recursos y pantallas por capas.** Ejecutar el validador de catálogos y las pruebas Python; añadir una prueba AndroidHost que compruebe traducciones representativas, plurales y el locale de fechas; ejecutar pruebas compartidas y Compose y generar el APK Debug. La CI de iOS permanece desactivada según la evidencia de AM-05, por lo que la cobertura iOS se comprueba por paridad del catálogo y auditoría estática.

## Risks / Trade-offs

- [Un placeholder puede cambiar de orden o tipo al traducir] → comparar firmas automáticamente y probar ejemplos con cadenas y plurales reales.
- [Un texto visible puede no aparecer en el inventario heurístico] → volver a generar el inventario y revisar manualmente los candidatos restantes en las pantallas del alcance.
- [Algunas cadenas base duplicadas tienen usos o sentidos distintos] → no modificar `base`; registrar una única traducción por clave y probar usos representativos.
- [El entorno de trabajo no tiene JDK ni dispositivo físico] → dejar registrados el bloqueo del build local y la evidencia física pendiente; no marcar esas comprobaciones como completadas sin el APK y las capturas del propietario.

## Migration Plan

No se requiere migración de preferencias ni de datos. El catálogo nuevo se distribuye con la aplicación. Si una versión presentara problemas, se puede revertir el catálogo `es` y las conversiones de literales sin alterar los valores guardados; el idioma base inglés seguirá disponible.
