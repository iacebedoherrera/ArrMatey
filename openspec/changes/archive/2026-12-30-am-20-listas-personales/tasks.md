# Tasks

## 1. Modelo de filtros y filtrado paginado

- [x] 1.1 Definir la captura serializable de filtros y la identidad/fuente de una lista; verificar serialización y ámbitos con pruebas comunes.
- [x] 1.2 Implementar filtrado por género, idioma, año, votos, disponibilidad y orden; verificar que `PagedData` conserva sus metadatos de paginación.

## 2. Persistencia local y operaciones de listas

- [x] 2.1 Añadir serialización tolerante y operaciones de crear/editar/eliminar/reordenar en DataStore; verificar que cada operación solo afecta al ámbito de instancia, usuario y fuente indicado.
- [x] 2.2 Añadir prueba de persistencia que reconstruya el store y recupere las listas y su orden guardados.

## 3. Integración de interfaz

- [x] 3.1 Integrar selección, creación, edición, eliminación y reordenamiento en la sección «Listas»; aplicar los filtros guardados al abrir la categoría y verificar las acciones con pruebas Compose.

## 4. Validación

- [x] 4.1 Ejecutar validación estricta de OpenSpec y los checks Android de los módulos afectados; registrar comandos y resultados en Jira.

## Workflow follow-up

- Crear una PR hacia `custom` y enlazarla en Jira y Kandev cuando haya una entrega revisable.
- Mantener la PR abierta hasta completar y validar la interfaz sobre la base `custom` actualizada; archivar OpenSpec y pasar AR-20 a «Listo» solo cuando todos los criterios y checks estén demostrados.
