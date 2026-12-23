# Design

## Context

Véase `proposal.md`. En `custom`, `Instance.notificationsEnabled` es un único interruptor Room; `NotificationManager.android.kt` crea canales para avisos locales programados y `NotificationReceiver` recibe esos avisos de AlarmManager. AR-11 está fusionada en `custom` y selecciona ntfy privado con ACL por tópico, TLS, caché configurada a 72 horas en su despliegue y entrega del relay al menos una vez. ntfy usa 12 horas por defecto si el servidor no cambia esa configuración. El prototipo FCM de AM-09 no forma parte del transporte aprobado.

## Goals / Non-Goals

**Goals:**

- Persistir preferencias de evento ligadas al ID estable de cada instancia y mantener compatibilidad con bases de datos y copias anteriores.
- Dar una respuesta visible cuando Android deniegue notificaciones y localizar canales y contenido.
- Recibir eventos de ntfy con reanudación, deduplicación y preferencias por instancia/categoría.
- Mantener separados los avisos locales actuales y la futura recepción de eventos remotos.

**Non-Goals:**

- Mantener una conexión de red persistente o consultar ntfy con frecuencia inferior a los 15 minutos mínimos de WorkManager.
- Conectar con el relay directamente; el relay de AR-11 ya entrega los eventos al tópico ntfy.
- Prometer entrega durante una detención forzada o contra las decisiones de ahorro de batería del sistema.

## Decisions

1. **Conservar el interruptor maestro y añadir categorías por instancia.** `notificationsEnabled` sigue siendo el control maestro; un campo persistido enumera categorías habilitadas para eventos remotos. Las categorías iniciales son Grab, Descarga completada, Import, Mejora y Error. La migración de Room y la deserialización de copias antiguas habilitan todas las categorías para no reducir preferencias existentes. Alternativa descartada: almacenar preferencias solo en DataStore, porque el resto de ajustes de instancia ya se exporta junto a `Instance`.

2. **Usar el ID de Room, no el nombre visible, como identidad interna.** Las preferencias, el canal y la clave de deduplicación se asocian al ID de la instancia. El nombre se usa solo para el texto del canal. Esto evita colisiones y mantiene las preferencias cuando cambia una etiqueta.

3. **Usar ntfy con sondeos acotados de WorkManager.** Cada ejecución solicita `GET <base>/<topic>/json?poll=1&since=<cursor>` con un token de solo lectura y termina al leer el lote. Se programa trabajo único al guardar la conexión/abrir la app y trabajo periódico al intervalo mínimo de 15 minutos. El endpoint debe ser HTTPS (salvo loopback), accesible desde el dispositivo y el token se cifra con Android Keystore. Se descarta una conexión persistente porque Android la restringe en Doze y requeriría mantener un servicio en primer plano visible.

4. **Transportar identidad en el campo ntfy `click`.** El relay añadirá una URI `arrmatey://notification/<eventId>?source=<radarr|sonarr>&instanceId=<id>&type=<type>`, porque ntfy no expone en el evento JSON el header privado `X-Event-ID`. `eventId` es el SHA-256 estable del relay y permite deduplicar aunque una entrega repetida reciba un ID ntfy nuevo. El campo `message` sigue conteniendo solo el nombre de medio o texto genérico.

5. **Crear canales por instancia y categoría con IDs deterministas.** El ID se deriva de valores internos estables; el nombre del canal está localizado. Android conserva la importancia que configure la persona, por lo que la app no intentará restablecerla al recrear un canal existente. Los canales se crearán cuando exista permiso y se publicará el evento.

6. **Mapear IDs remotos a instancias configuradas.** Cada instancia puede definir el ID que usa `WEBHOOK_INSTANCES`; si el campo queda vacío, se usa el ID Room decimal. Solo se procesa una instancia que coincida por fuente y este ID. El campo se exporta/importa con valor opcional y no altera los IDs ni las preferencias de instancias antiguas.

7. **Respetar el idioma de la aplicación y no mostrar errores libres.** Los tipos de evento y textos se localizan con los recursos existentes; un Error usa un mensaje general, evitando rutas locales, cabeceras, credenciales o texto libre del origen. Se conserva el idioma base para los demás idiomas y se añade español de España.

## Risks / Trade-offs

- [La entrega en segundo plano varía por fabricante y Doze] → WorkManager sondea como mínimo cada 15 minutos, pero el sistema puede retrasarlo. El dispositivo debe alcanzar el endpoint privado (por ejemplo, con Tailscale activo).
- [La persona puede bloquear un canal desde Android aunque el permiso de aplicación esté concedido] → dirigir a los ajustes de notificaciones y no interpretar el permiso global como garantía de entrega.
- [El relay puede publicar al menos una vez] → guardar de forma duradera `(source, instanceId, eventId)` y usar también un ID Android determinista con `setOnlyAlertOnce`.
- [Un evento puede llegar durante una detención forzada] → WorkManager no puede ejecutar mientras la aplicación esté forzada a detenerse; la interfaz explica que hay que abrirla de nuevo. Los mensajes ntfy pueden expirar al superar las 72 horas de retención configuradas en el despliegue de AR-11.

## Migration Plan

1. Incrementar Room de la versión 18 y añadir las categorías con valores predeterminados que conservan las preferencias anteriores.
2. Tratar el campo ausente en copias de seguridad antiguas como todas las categorías disponibles; no sobrescribir el interruptor maestro.
3. Publicar las preferencias, permiso, localización y conexión ntfy.
4. Para rollback, la versión anterior ignorará el nuevo campo de copia de seguridad; la columna adicional de Room se conserva y no requiere borrar datos.
