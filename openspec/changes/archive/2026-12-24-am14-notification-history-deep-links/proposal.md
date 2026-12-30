# Proposal

## Why

Los avisos remotos dejan de estar accesibles cuando desaparecen del área de notificaciones, y actualmente su enlace abre Actividad sin identificar el medio asociado. AR-14 necesita un historial local consultable y una navegación basada en la identidad estable del evento, con un retorno seguro cuando los datos no permiten resolver el destino.

## What Changes

- Guardar un historial local acotado de avisos recibidos, con estado leído/no leído y filtros por estado y tipo.
- Abrir la película, serie o descarga identificada por un aviso; cuando la identidad no sea suficiente o el elemento ya no exista, abrir el aviso en el historial.
- Mantener los eventos de importación distintos de la disponibilidad de Plex y anunciar disponibilidad solo tras una comprobación separada.
- Localizar por completo la pantalla, sus filtros, estados y acciones.

## Capabilities

### New Capabilities

### Modified Capabilities

- `android-notifications`: añadir historial local, estado de lectura, filtros, navegación segura y semántica de disponibilidad de Plex.

## Impact

Se amplía el almacenamiento Room compartido y el receptor Android de ntfy, se añade una pantalla al área Actividad y se actualizan los enlaces del relay para incluir identificadores de medios o descargas cuando estén disponibles. Se añaden cadenas en inglés y español de España, además de migración de base de datos y pruebas.
