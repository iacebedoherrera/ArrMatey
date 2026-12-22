# Design

## Context

Véase `proposal.md`. En `custom`, `Instance.notificationsEnabled` es un único interruptor Room; `NotificationManager.android.kt` crea canales para avisos locales programados y `NotificationReceiver` recibe esos avisos de AlarmManager. Existe un prototipo FCM aislado, pero la aplicación no declara un receptor de mensajes. AR-11 mantiene ntfy y el relay en validación, así que todavía no hay contrato de entrega Android confirmado.

## Goals / Non-Goals

**Goals:**

- Persistir preferencias de evento ligadas al ID estable de cada instancia y mantener compatibilidad con bases de datos y copias anteriores.
- Dar una respuesta visible cuando Android deniegue notificaciones y localizar canales y contenido.
- Definir deduplicación y reconexión usando el identificador estable que entregue el transporte.
- Mantener separados los avisos locales actuales y la futura recepción de eventos remotos.

**Non-Goals:**

- Elegir, desplegar o publicar el transporte mientras AR-11 siga abierta.
- Consultar el relay periódicamente o mantener un servicio persistente de red sin una decisión y validación de AM-11.
- Prometer entrega durante una detención forzada o contra las decisiones de ahorro de batería del sistema.

## Decisions

1. **Conservar el interruptor maestro y añadir categorías por instancia.** `notificationsEnabled` sigue siendo el control maestro; un campo persistido enumera categorías habilitadas para eventos remotos. Las categorías iniciales son Grab, Descarga completada, Import, Mejora y Error. La migración de Room y la deserialización de copias antiguas habilitan todas las categorías para no reducir preferencias existentes. Alternativa descartada: almacenar preferencias solo en DataStore, porque el resto de ajustes de instancia ya se exporta junto a `Instance`.

2. **Usar el ID de Room, no el nombre visible, como identidad interna.** Las preferencias, el canal y la clave de deduplicación se asocian al ID de la instancia. El nombre se usa solo para el texto del canal. Esto evita colisiones y mantiene las preferencias cuando cambia una etiqueta.

3. **Mantener los avisos remotos en un receptor separado.** El BroadcastReceiver existente atiende alarmas locales; se conserva su comportamiento. El nuevo componente remoto será adaptador del transporte que confirme AM-11 y delegará el filtrado y la presentación en componentes pequeños. Alternativa descartada: ampliar el receptor local para leer cargas externas, porque mezclaría ciclos de vida y supuestos de seguridad distintos.

4. **Deduplicar por `(instanceId, eventId)` y reutilizar el identificador Android de aviso.** El estado procesado será duradero. El mismo evento no generará un segundo sonido ni una segunda tarjeta tras un reenvío; la publicación reemplaza la tarjeta existente si una recuperación ocurre alrededor del límite entre persistencia y publicación. El contrato de AM-11 debe aportar un `eventId` estable y semántica de reintento antes de implementar esta parte.

5. **Crear canales por instancia y categoría con IDs deterministas.** El ID se deriva de valores internos estables; el nombre del canal está localizado. Android conserva la importancia que configure la persona, por lo que la app no intentará restablecerla al recrear un canal existente. Los canales se crearán cuando exista permiso y se publicará el evento.

6. **No elegir aún el receptor ni la política de conexión.** AM-09 recomendó provisionalmente relay privado + FCM y consideró ntfy/UnifiedPush como alternativa. AR-11 configura ntfy y el relay pero no ha completado el smoke test Docker ni cerrado el contrato móvil. No se conectará el receptor ni se afirmará que funciona la reconexión hasta que AM-11 publique esa decisión y una evidencia ejecutable.

7. **Respetar el idioma de la aplicación y no mostrar errores libres.** Los tipos de evento y textos se localizan con los recursos existentes; un Error usa un mensaje general, evitando rutas locales, cabeceras, credenciales o texto libre del origen. Se conserva el idioma base para los demás idiomas y se añade español de España.

## Risks / Trade-offs

- [La entrega en segundo plano varía por fabricante, Doze y prioridades del transporte] → explicar el comportamiento, evitar polling frecuente y validar el transporte elegido con la aplicación cerrada y en ahorro de batería.
- [La persona puede bloquear un canal desde Android aunque el permiso de aplicación esté concedido] → dirigir a los ajustes de notificaciones y no interpretar el permiso global como garantía de entrega.
- [La deduplicación depende de un ID estable de AM-11] → dejar receptor, reconexión y criterios dependientes sin completar hasta verificar ese contrato.
- [Un evento puede llegar durante una detención forzada] → no se presupone que Android arranque la app; la interfaz explica que hay que abrirla de nuevo y que los mensajes retenidos pueden expirar.

## Migration Plan

1. Incrementar Room de la versión 18 y añadir las categorías con valores predeterminados que conservan las preferencias anteriores.
2. Tratar el campo ausente en copias de seguridad antiguas como todas las categorías disponibles; no sobrescribir el interruptor maestro.
3. Publicar las piezas independientes de preferencias, permiso y localización. Integrar el receptor solo después de cerrar AM-11.
4. Para rollback, la versión anterior ignorará el nuevo campo de copia de seguridad; la columna adicional de Room se conserva y no requiere borrar datos.
