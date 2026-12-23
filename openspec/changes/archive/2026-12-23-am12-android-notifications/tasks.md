# Tasks

## 1. Preferencias por instancia y evento

- [ ] 1.1 Añadir las categorías de aviso al modelo `Instance` y migrar Room desde la versión 18; verificar que la migración conserva el interruptor maestro y que las categorías se serializan correctamente.
- [ ] 1.2 Incluir las categorías en exportación e importación con valores por defecto compatibles con copias antiguas; verificar ambos formatos.
- [ ] 1.3 Mostrar y persistir interruptores por categoría en la configuración de cada instancia; verificar que las preferencias de dos instancias no se mezclan.

## 2. Permiso, canales y presentación localizada

- [ ] 2.1 Gestionar permiso concedido o denegado en la configuración; si se deniega, explicar el estado y ofrecer acceso a ajustes Android; verificar los dos resultados.
- [x] 2.2 Definir nombres de canal y textos de Grab, Descarga completada, Import, Mejora y Error en español y en el idioma base; verificar resolución de recursos y canal estable por instancia/categoría.
- [x] 2.3 Añadir en la interfaz una explicación localizada de Doze, ahorro de batería y detención forzada; verificar que indica que hace falta abrir de nuevo la aplicación tras forzar su detención.

## 3. Receptor ntfy y entrega idempotente

- [x] 3.1 Integrar el receptor Android con sondeos ntfy autenticados, token cifrado, cursor y sobre estable del relay; verificar mensajes válidos e inválidos y la publicación de metadatos del relay.
- [x] 3.2 Aplicar preferencias por instancia y categoría antes de publicar Grab, Import y Error; verificar también que un evento deshabilitado no notifica.
- [ ] 3.3 Persistir identidad `(source, instanceId, eventId)` y reanudar entregas nuevas tras reconexión sin repetir avisos; verificar reenvío duplicado y entrega pendiente con el formato ntfy de AR-11.

## 4. Validación y evidencia

- [x] 4.1 Ejecutar los checks Android afectados, generar un APK Debug instalable y registrar comandos y resultados; verificar que el build termina correctamente.
- [ ] 4.2 Validar en un Android real los permisos, Grab/Import/Error, canales, reintento tras reconectar y detención forzada; adjuntar evidencia y registrar las limitaciones observadas.
