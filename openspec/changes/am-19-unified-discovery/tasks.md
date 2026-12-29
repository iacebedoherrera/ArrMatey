# Tasks

## 1. Navegación y procedencia

- [x] 1.1 Añadir las secciones Para ti, Películas y Series como vistas de categorías existentes; verificar el mapeo de secciones con pruebas del modelo compartido.
- [x] 1.2 Añadir Listas con estado seguro si su fuente no está disponible y mostrar la fuente TMDB/Seerr; verificar el estado de indisponibilidad y las etiquetas con pruebas de UI.
- [x] 1.3 Mantener filtros y apertura de ficha desde cada sección disponible; verificar el paso del resultado seleccionado al callback de apertura con una prueba de UI.

## 2. Ficha y solicitud

- [x] 2.1 Confirmar que la ficha muestra datos y disponibilidad de las fuentes configuradas y oculta acciones incompatibles con contenido disponible o solicitado; verificar con pruebas del estado de ficha y disponibilidad.
- [x] 2.2 Evitar dos envíos concurrentes de una misma solicitud desde la ficha; verificar que activaciones repetidas producen una sola llamada en una prueba compartida.

## 3. Catálogo de Listas de AM-17

- [ ] 3.1 Tras integrar AM-17 en `custom`, conectar su catálogo y filtros a Listas, conservar la procedencia y verificar listado, filtro, ficha y fallo de proveedor con pruebas de integración/UI. Bloqueado mientras la PR #35 siga sin integrar.

## 4. Validación y evidencia

- [x] 4.1 Ejecutar los checks Android afectados y registrar el resultado completo; si el entorno impide arrancar Gradle, adjuntar el error verificable y los checks alternativos que sí se ejecutaron.
- [x] 4.2 Registrar en Jira la decisión técnica, limitaciones, commit/PR y resultados de pruebas; verificar que la ficha AR-18 conserva el bloqueo de AM-17 hasta resolver el punto 3.1.

## Workflow follow-up

- Archivar OpenSpec, abrir PR hacia `custom` y fusionarla solo cuando AM-17 esté integrado, todos los criterios estén implementados y los checks requeridos pasen.
- Si la dependencia o la validación sigue bloqueada, dejar la PR abierta y el cambio OpenSpec sin archivar.
