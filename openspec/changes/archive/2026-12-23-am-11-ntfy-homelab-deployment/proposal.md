# Proposal

## Why

AM-10 ya recibe webhooks autenticados y los entrega a ntfy, pero el repositorio no incluye una forma reproducible de ejecutar ambos servicios con ACL, retención y comprobaciones operativas. AM-11 necesita un entorno de prueba privado que permita demostrar el recorrido de un evento sin modificar el homelab ni publicar puertos en Internet.

## What Changes

- Añadir una definición Docker Compose para ntfy, `webhookRelay` y una entrada TLS de prueba, con persistencia y límites de retención explícitos.
- Configurar por defecto ACL de denegación, un tópico nombrado por usuario y credenciales externas al repositorio.
- Empaquetar `webhookRelay` como imagen JVM reproducible y añadir comprobaciones de salud y un smoke test del recorrido autenticado.
- Documentar acceso privado mediante Tailscale Serve y el procedimiento de parada/rollback; no aplicar cambios al homelab.
- Purgar de SQLite los eventos ya entregados que superen la retención configurada, conservando pendientes y fallidos para reintento o diagnóstico.

## Capabilities

### New Capabilities

- `private-notification-transport`: despliegue privado de ntfy y `webhookRelay`, ACL por usuario y tópico, TLS de entrada, caché/retención y operación verificable.

### Modified Capabilities

Ninguna.

## Impact

Afecta a `webhookRelay` (configuración, persistencia, empaquetado y documentación), a los archivos de despliegue de integración y a una nueva capacidad OpenSpec. No cambia APIs públicas de ArrMatey ni aplica configuración de red, Tailscale o servicios del homelab.
