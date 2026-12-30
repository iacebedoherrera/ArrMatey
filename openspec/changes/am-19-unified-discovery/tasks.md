# Tasks

## 1. Navegación y procedencia

- [ ] 1.1 Añadir las secciones Para ti, Películas, Series y Listas como vistas de categorías existentes; verificar el mapeo de categorías visibles con pruebas del modelo compartido.
- [ ] 1.2 Conectar Listas con los catálogos TMDB/Seerr de AM-17 y mantener un estado seguro cuando no haya categorías disponibles; verificar etiquetas y estado vacío con pruebas de UI.
- [ ] 1.3 Mantener filtros y apertura de ficha desde cada lista; verificar el paso de la categoría seleccionada y el resultado al callback de apertura con pruebas de UI.

## 2. Ficha y solicitud

- [x] 2.1 Confirmar que la ficha muestra datos y disponibilidad de las fuentes configuradas y oculta acciones incompatibles con contenido disponible o solicitado; verificar con pruebas del estado de ficha y disponibilidad.
- [x] 2.2 Evitar dos envíos concurrentes de una misma solicitud desde la ficha; verificar que activaciones repetidas producen una sola llamada en una prueba compartida.

## 3. Catálogo de Listas de AM-17

- [ ] 3.1 Conectar los catálogos y filtros de AM-17 a Listas, conservar la procedencia y verificar listado, filtro, apertura de categoría/ficha y estado de error del proveedor con pruebas de integración/UI.

## 4. Validación y evidencia

- [ ] 4.1 Ejecutar los checks Android afectados y registrar el resultado completo; si el entorno impide arrancar Gradle, adjuntar el error verificable y los checks alternativos que sí se ejecutaron.
- [ ] 4.2 Registrar en Jira la decisión técnica, limitaciones, commit/PR y resultados de pruebas; verificar que la ficha AR-18 refleja la integración de AM-17.

## Workflow follow-up

- Archivar OpenSpec, abrir PR hacia `custom` y fusionarla solo cuando AM-17 esté integrado, todos los criterios estén implementados y los checks requeridos pasen.
- Si la dependencia o la validación sigue bloqueada, dejar la PR abierta y el cambio OpenSpec sin archivar.
