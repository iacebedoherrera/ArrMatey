# Proposal

## Why

ArrMatey solo programa notificaciones locales y guarda un interruptor global por instancia. La entrega remota de eventos, las preferencias por tipo y el comportamiento ante permisos denegados necesitan una base coherente. AR-11 seleccionó ntfy privado; el cliente Android debe leer su contrato real y recuperar mensajes tras interrupciones.

## What Changes

- Añadir preferencias persistentes por instancia y categoría de evento, conservando los avisos locales existentes.
- Explicar la denegación del permiso Android y ofrecer acceso a los ajustes del sistema.
- Definir canales e identidad de notificación estables y textos localizados para los eventos admitidos.
- Implementar recepción ntfy en Android, sondeos reanudables y deduplicación/reconexión a partir del contrato privado de AM-11.
- Ampliar el contrato de publicación del relay para exponer en ntfy la identidad estable y el tipo de cada evento sin añadirlos al texto visible.
- Documentar las restricciones de Doze, permisos y detención forzada, sin prometer entrega inmediata.

## Capabilities

### New Capabilities

- `android-notifications`: preferencias, permisos, presentación y entrega de notificaciones de eventos en Android.

### Modified Capabilities

- `private-notification-transport`: añade metadatos de evento estables al mensaje ntfy para el consumidor Android.

## Impact

Se verán afectados el relay de webhooks, el cliente Android, el modelo `Instance` y su esquema Room, la exportación/importación de copias de seguridad, los controles de configuración Android y los recursos de idioma. La recepción requiere configurar un endpoint ntfy accesible desde el dispositivo y un token de solo lectura.
