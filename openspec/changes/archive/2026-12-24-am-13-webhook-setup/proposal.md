# Propuesta

## Why

`webhookRelay` recibe eventos Connect de Radarr y Sonarr, pero ArrMatey todavía obliga a configurar cada instancia a mano. Una configuración incorrecta, repetida o con permisos insuficientes puede dejar conexiones duplicadas o alterar integraciones que el usuario ya tenía.

## What Changes

- Añadir a Integraciones una guía manual con URL Connect, identidad de instancia y eventos compatibles.
- Añadir detección, prueba y configuración opcional mediante la API de Connect en Radarr y Sonarr.
- Exigir confirmación antes de crear una conexión por API; no reemplazar ni borrar automáticamente conexiones existentes.
- Permitir desactivar y volver a activar la conexión de ArrMatey. Reservar la eliminación para un rollback confirmado y limitado a una entrada que la app haya creado.
- Añadir pruebas que cubran repetición, permisos/fallos y reversibilidad.

## Capacidades

### Nuevas

- `arr-connect-webhook-setup`: guía manual y administración segura de la conexión del relay en Radarr/Sonarr.

### Modificadas

Ninguna.

## Impacto

Se verán afectados los clientes de API Arr compartidos, la pantalla de Integraciones Android, sus recursos de idioma y las pruebas. No se cambia `webhookRelay` ni se amplía la compatibilidad más allá de Radarr 7.x y Sonarr 4.x que ya documenta AM-10.
