# Design

## Context

Véase `proposal.md` y `specs/android-notifications/spec.md`. AR-12 recibe avisos de ntfy en `NtfyNotificationWorker`, guarda el cursor y deduplica por fuente, instancia remota e ID estable del relay. El evento actual expone el título, pero el enlace de notificación abre Actividad sin resolver el contenido. Room está en la versión 19; la app ya dispone de búsqueda Plex y de rutas de detalle para Radarr, Sonarr y clientes de descarga.

## Goals / Non-Goals

**Goals:**

- Mantener eventos deduplicados y un historial local transaccional con límite fijo.
- Resolver destinos solo con IDs y correspondencias únicas; conservar el historial como fallback.
- Consultar Plex por separado para eventos Import y fallar de forma cerrada ante ausencia, error o ambigüedad.
- Mantener el historial disponible aunque Android bloquee las notificaciones del sistema.

**Non-Goals:**

- Cambiar la configuración de Radarr, Sonarr, Plex o ntfy.
- Consultar Plex para eventos distintos de Import ni prometer disponibilidad inmediata.
- Sincronizar el historial entre dispositivos o exportarlo en copias de seguridad.

## Decisions

1. **Room para persistencia y límite de 200 eventos.** Añadir una entidad con clave primaria `(source, remoteInstanceId, eventId)` codificada como el `eventKey` existente. Guardar instante, tipo, título, IDs de medio/descarga, instancia local asociada, estado leído y resultado de Plex. Una operación transaccional inserta o actualiza el evento y elimina filas fuera de las 200 más recientes. Room se elige frente a `SharedPreferences` porque el historial necesita observación reactiva, filtros y cambios de lectura sin carreras entre el worker y la interfaz.

2. **Ampliar el enlace sin romper eventos existentes.** El relay añadirá al URI actual los IDs de medio y archivo, año e identificadores de descarga disponibles. Los campos nuevos serán opcionales en el parser del cliente, por lo que un relay de AR-12 que aún use el URI antiguo seguirá generando un evento y la app abrirá el historial si no puede resolver el destino.

3. **Comprobación independiente de Plex con coincidencia estricta.** Para Import, el worker consultará el repositorio Plex configurado usando título, tipo derivado de Radarr/Sonarr y año cuando exista. Solo una coincidencia exacta y única se marca como disponible. Cero coincidencias se marca como no confirmado; errores, integración ausente o resultados múltiples se marcan como no verificados. El texto de notificación se construye con ese resultado; el tipo Import nunca se presenta por sí solo como disponibilidad.

4. **Resolver los destinos en el cliente Android.** El evento conserva IDs estables para que `MainActivity` y la pantalla de historial usen las rutas existentes de detalle. Los avisos Grab y de descarga completada abren la descarga solo si incluyen un ID y el cliente coincide de forma única; los demás eventos usan el ID de medio y su instancia Radarr/Sonarr. Si falta cualquier condición o la instancia ya no existe, se abre el aviso guardado en el historial; no se busca por título aproximado. El relay actual no emite `DOWNLOAD_COMPLETED`, tal como documenta AM-10; el resolver queda preparado para un evento de ese tipo si lo entrega otro transporte.

5. **Historial dentro del área Actividad.** Añadir una ruta de historial accesible desde la barra de Actividad, con filtros Todo/No leído y tipo de evento, estado visible y acción para alternar leído/no leído. Abrir una fila marca el aviso como leído antes de resolver su destino.

6. **Localizar todas las cadenas de la pantalla y los mensajes de importación.** Añadir recursos en los dos catálogos existentes (inglés base y español de España). Las cadenas de Import distinguen importación, disponibilidad confirmada y disponibilidad no confirmada.

## Risks / Trade-offs

- [La búsqueda Plex por título puede encontrar remakes o duplicados] → exigir tipo correcto, año cuando esté disponible y una única coincidencia exacta; ante duda no confirmar disponibilidad.
- [Eventos de versiones antiguas del relay no incluyen IDs de destino] → aceptar el formato anterior y usar el historial como fallback.
- [La migración de Room debe conservar datos de instancias y preferencias] → crear una tabla independiente en 19→20, sin reescribir tablas existentes, y probar la migración.
- [La caché de deduplicación y el historial tienen retenciones distintas] → usar el mismo eventKey para upsert idempotente y permitir reconstruir el historial cuando el transporte reenvíe un evento vigente.

## Migration Plan

1. Añadir la tabla e índice de historial mediante la migración Room 19→20 y exportar el esquema 20.
2. Publicar parser compatible con enlaces anteriores y relay con campos opcionales nuevos.
3. Verificar la migración, persistencia, filtros, rutas y estados Plex en pruebas locales.
4. Para rollback, la app anterior ignora los enlaces nuevos y conserva las tablas adicionales de Room; no se requiere borrar datos.
