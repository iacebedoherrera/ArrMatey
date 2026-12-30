# Tasks

## 1. Consultas TMDB mediante Seerr

- [ ] 1.1 Añadir el modelo de consulta de catálogo y mapear página, género, fechas por tipo de medio, orden y votos a Seerr; verificar con pruebas HTTP que los parámetros y las fechas inclusivas son correctos.
- [ ] 1.2 Limitar la paginación a las páginas 1–500 y conservar el orden determinista de la lista por valoración; verificar los límites 499→500 y la ausencia de petición a 501 con pruebas.

## 2. Filtros, caché y estados

- [ ] 2.1 Añadir selección de año y mínimo de votos a los filtros de Descubrir, manteniendo el filtrado por género; verificar películas y series de 2026 y resultados inferiores al mínimo con pruebas unitarias.
- [ ] 2.2 Conservar la caché de sesión al recargar, distinguir error, respuesta vacía y falta de red con o sin datos; verificar cada transición y el reintento con pruebas del controlador de paginación.

## 3. Presentación y atribución

- [ ] 3.1 Mostrar la fuente TMDB en listas y añadir logotipo/aviso en Acerca de; añadir estados localizados de error, vacío y offline y verificar los catálogos, recursos y pruebas de interfaz disponibles.

## 4. Validación integrada y evidencia

- [ ] 4.1 Ejecutar `openspec validate am-17-tmdb-discovery-catalog --strict`, los checks Android compartidos definidos por `AGENTS.md` y `git diff --check`; registrar resultados reales y revisar el diff completo.
- [ ] 4.2 Registrar en Jira el commit/PR, decisiones, comandos y resultados demostrados; verificar que AR-17 está en En revisión antes de solicitar revisión.

## Workflow follow-up

- Archivar OpenSpec después de que los criterios y checks estén demostrados y Jira contenga la evidencia.
- Fusionar la PR hacia `custom` y pasar Jira a Listo únicamente si los checks están verdes y no quedan decisiones ni bloqueos.

## Evidencia de validación actual

- `npx --yes @fission-ai/openspec@latest validate am-17-tmdb-discovery-catalog --strict`: correcto.
- `git diff --check`: correcto.
- XML de `base/strings.xml` y `es/strings.xml`: parseado correctamente.
- El comando Android de `AGENTS.md` no pudo iniciar Gradle: no hay `java` en `PATH` y `JAVA_HOME` no está configurado. La tarea 4.1 permanece pendiente hasta ejecutar ese comando con JDK 21.
- El run CI `52473603039` encontró formato pendiente y dos expectativas incorrectas en `PagingControllerTest`; el run `52651868332` ya pasó los 657 tests, pero Spotless aún señaló formato en `DiscoverFilterState.kt` y `SeerrClient.kt`. Esas correcciones están preparadas en la rama y esperan otra ejecución.
- Se buscó `*/bin/java` en el sistema de archivos de esta sesión y no se encontró un JDK local reutilizable.
