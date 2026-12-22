# Proposal

## Why

ArrMatey solo programa notificaciones locales y guarda un interruptor global por instancia. La entrega remota de eventos, las preferencias por tipo y el comportamiento ante permisos denegados necesitan una base coherente; el transporte de fondo permanece condicionado por la finalización de AM-11.

## What Changes

- Añadir preferencias persistentes por instancia y categoría de evento, conservando los avisos locales existentes.
- Explicar la denegación del permiso Android y ofrecer acceso a los ajustes del sistema.
- Definir canales e identidad de notificación estables y textos localizados para los eventos admitidos.
- Dejar especificado el receptor Android, el contrato de evento y la deduplicación/reconexión como trabajo bloqueado hasta que AM-11 cierre y publique el contrato del transporte.
- Documentar las restricciones de Doze, permisos y detención forzada, sin prometer entrega inmediata.

## Capabilities

### New Capabilities

- `android-notifications`: preferencias, permisos, presentación y entrega de notificaciones de eventos en Android.

### Modified Capabilities

Ninguna.

## Impact

Se verán afectados el modelo `Instance` y su esquema Room, la exportación/importación de copias de seguridad, los controles de configuración Android, los recursos de idioma y la presentación de notificaciones. La integración con el transporte remoto depende del resultado de AR-11; no se añadirá un transporte alternativo ni se marcarán sus criterios como satisfechos mientras esa dependencia siga abierta.
