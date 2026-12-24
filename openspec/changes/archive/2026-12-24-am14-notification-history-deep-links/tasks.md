# Tasks

## 1. Persistencia del historial

- [x] 1.1 Añadir entidad, DAO y repositorio Room para registrar avisos por `eventKey`, actualizar su estado leído y conservar 200 filas; verificar deduplicación, orden y límite con pruebas.
- [x] 1.2 Añadir migración Room 19→20 y esquema exportado; verificar que una base 19 conserva sus datos y puede abrirse en la versión 20.

## 2. Identidad de eventos y destinos

- [x] 2.1 Propagar desde el relay los IDs de medio, archivo, año y descarga que existan en el webhook; verificar el URI publicado con pruebas del normalizador y `NtfyPublisher`.
- [x] 2.2 Ampliar el parser Android para metadatos opcionales y compatibilidad con enlaces anteriores; verificar los casos con y sin identificadores.

## 3. Disponibilidad de Plex

- [x] 3.1 Consultar Plex por separado en eventos Import y confirmar solo una coincidencia exacta de tipo, título y año disponible; verificar ausencia, duplicados y errores con pruebas.
- [x] 3.2 Guardar el resultado de Plex y localizar los mensajes de importación; verificar que solo una consulta confirmada permite afirmar disponibilidad.

## 4. Historial y navegación

- [x] 4.1 Añadir la pantalla de historial con filtros por leído/no leído y tipo, acciones de lectura y recursos completos en inglés y español; verificar filtros, cambio de estado y cadenas.
- [x] 4.2 Resolver enlaces de avisos a detalles de medio o descarga por IDs y correspondencias únicas; verificar que los casos ausentes o ambiguos abren el aviso en el historial.

## 5. Integración y seguimiento

- [x] 5.1 Ejecutar las pruebas relevantes de Gradle y `openspec validate`; registrar resultados reales y corregir cualquier fallo.
- [x] 5.2 Registrar en AR-14 las decisiones y resultados, enlazar el commit o PR y mantener el ticket en revisión hasta demostrar los criterios.
