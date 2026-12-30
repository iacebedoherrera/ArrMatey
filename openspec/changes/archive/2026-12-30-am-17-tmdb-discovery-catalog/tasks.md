# Tasks

## 1. Consultas TMDB mediante Seerr

- [x] 1.1 Añadir el modelo de consulta de catálogo y mapear página, género, fechas por tipo de medio, orden y votos a Seerr; verificar con pruebas HTTP que los parámetros y las fechas inclusivas son correctos.
- [x] 1.2 Limitar la paginación a las páginas 1–500 y conservar el orden determinista de la lista por valoración; verificar los límites 499→500 y la ausencia de petición a 501 con pruebas.

## 2. Filtros, caché y estados

- [x] 2.1 Añadir selección de año y mínimo de votos a los filtros de Descubrir, manteniendo el filtrado por género; verificar películas y series de 2026 y resultados inferiores al mínimo con pruebas unitarias.
- [x] 2.2 Conservar la caché de sesión al recargar, distinguir error, respuesta vacía y falta de red con o sin datos; verificar cada transición y el reintento con pruebas del controlador de paginación.

## 3. Presentación y atribución

- [x] 3.1 Mostrar la fuente TMDB en listas y añadir logotipo/aviso en Acerca de; añadir estados localizados de error, vacío y offline y verificar los catálogos, recursos y pruebas de interfaz disponibles.

## 4. Validación integrada y evidencia

- [x] 4.1 Ejecutar `openspec validate am-17-tmdb-discovery-catalog --strict`, los checks Android compartidos definidos por `AGENTS.md` y `git diff --check`; registrar resultados reales y revisar el diff completo.
- [x] 4.2 Registrar en Jira el commit/PR, decisiones, comandos y resultados demostrados; verificar que AR-17 está en En revisión antes de solicitar revisión.

## Workflow follow-up

- Archivar OpenSpec después de que los criterios y checks estén demostrados y Jira contenga la evidencia.
- Fusionar la PR hacia `custom` y pasar Jira a Listo únicamente si los checks están verdes y no quedan decisiones ni bloqueos.

## Evidencia de validación actual

- `npx --yes @fission-ai/openspec@latest validate am-17-tmdb-discovery-catalog --strict`: correcto.
- `git diff --check`: correcto.
- XML de `base/strings.xml` y `es/strings.xml`: parseado correctamente.
- Este contenedor no tiene un ejecutable `*/bin/java` ni JDK local reutilizable; GitHub CI usó JDK 21.
- El run CI `52473603039` encontró formato pendiente y dos expectativas incorrectas en `PagingControllerTest`; `52651868332` pasó 657 tests y señaló formato restante. Ambos problemas se corrigieron.
- El run CI final `52653350266` terminó con `Lint, Test, and Build Android`, `Detect Changes` y `Android Status Check` en verde.
- Se buscó `*/bin/java` en el sistema de archivos de esta sesión y no se encontró un JDK local reutilizable.
