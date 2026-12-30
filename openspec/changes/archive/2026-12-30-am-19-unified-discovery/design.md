# Design

## Context

La portada de Descubrir ya compone secciones de Seerr, las rutas de categoría comparten filtros y paginación, y los resultados pueden abrir `UnifiedMediaDetailsScreen`. `DiscoverViewModel` enriquece resultados con coincidencias de bibliotecas Arr y Plex. AM-17 está integrado en `custom` y aporta los catálogos TMDB, filtros, ordenación, paginación y estados de error.

## Goals / Non-Goals

**Goals:**

- Agrupar las categorías existentes bajo cuatro secciones de navegación sin crear flujos de datos duplicados.
- Conservar la apertura de las fichas unificadas e identificar que el catálogo de descubrimiento procede de TMDB a través de Seerr.
- Hacer que la acción de solicitud tolere activaciones concurrentes en la misma ficha.
- Mostrar en Listas los catálogos de AM-17 y abrirlos con los filtros y la navegación existentes.

**Non-Goals:**

- Reimplementar filtros, ordenación o paginación que pertenecen a AM-17.
- Añadir proveedores IMDb o rankings oficiales que no están disponibles en `custom`.
- Definir una segunda ficha o un segundo mecanismo de solicitud.

## Decisions

1. **Las secciones son una vista sobre las categorías actuales.** Para ti conserva todas las categorías configuradas; Películas y Series muestran sus categorías respectivas. Así se preservan filtros, paginación y preferencias existentes. Se podría crear un ViewModel por pestaña, pero duplicaría controladores y estados.
2. **Listas reutiliza las categorías de AM-17.** Cada elemento de catálogo llama a la navegación existente `onSeeMore(category)`, que abre `DiscoverCategoryScreen` con filtros, orden y paginación de `DiscoverViewModel`. Las preferencias de categorías visibles se aplican también a Listas; no se duplica la consulta ni el controlador.
3. **Los resultados siguen usando la ruta de ficha unificada.** La navegación conserva el tipo y el ID TMDB, de modo que disponibilidad, metadatos y acciones de Seerr/Arr/Plex se resuelven desde la ficha ya existente.
4. **La procedencia se presenta junto al catálogo.** Las secciones de películas y series identifican TMDB como fuente y Seerr como servicio de acceso; no se atribuyen puntuaciones de IMDb ni rankings oficiales sin integración presente.
5. **La protección local de solicitud se aplica antes de suspender.** Una exclusión mutua evita que varios toques lancen solicitudes concurrentes desde la misma ficha. Los estados de solicitud ya existentes siguen controlando disponibilidad y presentación; la idempotencia remota entre dispositivos requeriría soporte del proveedor.

## Risks / Trade-offs

- [El proveedor Seerr no está configurado o falla] → Descubrir conserva su estado sin instancia o los estados de error/reintento de la pantalla de categoría; no crea un catálogo paralelo.
- [Estado de solicitud desactualizado entre dispositivos] → Se mantiene la comprobación de Seerr y se bloquean envíos simultáneos locales; una garantía global requeriría una clave idempotente aceptada por Seerr.
- [No hay JDK en el entorno] → Se intentarán los checks documentados y se registrará el error de entorno si Gradle no puede arrancar.

## Migration Plan

No hay migración de datos. Se mantienen los valores serializados de categorías y las rutas de detalle. La reversión consiste en revertir los cambios de UI y del guard de solicitud; no requiere alterar preferencias persistidas.
