# Design

## Context

`webhookRelay` ya valida Basic Auth por instancia, persiste en SQLite y entrega a un tópico ntfy mediante token Bearer. Su configuración actual usa un único tópico por proceso y no purga eventos entregados. El entorno de esta tarea no tiene Docker ni acceso configurado al homelab; la entrega se prepara como archivos revisables y una prueba reproducible, sin ejecutar infraestructura externa.

## Goals / Non-Goals

**Goals:**

- Proveer una pila local de prueba de ntfy, `webhookRelay` y proxy con TLS, aislada en una red Docker interna.
- Limitar la publicación del relay y la lectura del destinatario a un tópico nombrado para ese usuario, con denegación por defecto.
- Acotar caché ntfy a 72 horas y eventos ya entregados a 30 días; conservar eventos pendientes o fallidos.
- Mantener puertos del host ligados a `127.0.0.1` y documentar el uso opcional de Tailscale Serve sin Funnel.
- Incluir una prueba que valida TLS, autorización del webhook, publicación y lectura del evento.

**Non-Goals:**

- Aplicar cambios en Proxmox, Docker, DNS, firewall, Tailscale o instancias reales de Radarr/Sonarr.
- Habilitar acceso público, emitir certificados públicos o almacenar secretos reales en Git.
- Implementar distribución multiusuario desde una única instancia de relay; la configuración de referencia es un despliegue por usuario y tópico.

## Decisions

1. **Compose como entorno de prueba, sin publicar puertos en interfaces externas.** La red de servicios es interna; solo Caddy publica `127.0.0.1:18443` para la prueba TLS y `127.0.0.1:18080` como destino local opcional de Tailscale Serve. Se eligió Compose para que el mismo conjunto reproducible incluya ntfy, el relay y la terminación TLS; un despliegue real queda fuera de esta ejecución.

2. **TLS en la entrada y HTTP solo dentro del namespace privado.** Caddy usa su CA local para el smoke test. El relay comparte el namespace de red de ntfy y publica hacia `http://127.0.0.1`, excepción loopback ya admitida por `NtfyPublisher`. Para acceso remoto, el operador puede usar Tailscale Serve sobre el puerto loopback 18080, que termina HTTPS dentro del tailnet. No se usa Funnel ni se exponen las direcciones internas de ntfy o del relay.

3. **ACL declarativa y tópico por usuario.** ntfy se configura con `auth-default-access=deny-all`; el usuario del relay recibe escritura únicamente en el tópico `arrmatey-<usuario>`, y el destinatario solo lectura en ese tópico. El token del relay es un token de usuario y hereda sus permisos, así que no recibe rol administrador. Los hashes, tokens y credenciales Basic viven en `.env`, ignorado por Git.

4. **Retención separada para transporte y outbox.** ntfy conserva mensajes en SQLite durante 72 horas. El relay elimina cada hora los eventos `DELIVERED` con más de 30 días; los eventos `PENDING` y `FAILED_FINAL` permanecen para reintento o diagnóstico. Ambos valores se configuran mediante variables de entorno y tienen esos valores por defecto.

5. **Imagen del relay construida desde el wrapper del repositorio.** Un Dockerfile multi-stage ejecuta `:webhookRelay:installDist` con JDK 21 y empaqueta solo la distribución JVM en la imagen runtime. Los servicios ntfy y Caddy usan tags fijados; el archivo `.env.example` permite actualizar la versión de ntfy de forma explícita.

6. **Prueba de extremo a extremo desde el host.** Un script usa el certificado raíz local de Caddy, envía un fixture Radarr con Basic Auth incorrecto y espera `401`, envía otro evento único con credenciales correctas, consulta el tópico con token de lectura y comprueba el mensaje. También comprueba la denegación de lectura anónima. La prueba nunca configura ni contacta servicios del homelab.

## Risks / Trade-offs

- [El entorno de ejecución actual no tiene Docker ni Compose] → validar localmente cambios de Kotlin y OpenSpec; documentar que el smoke test de Compose queda sin ejecutar en este entorno.
- [La CA local de Caddy no es de confianza fuera del test] → el smoke test extrae y confía explícitamente en su certificado raíz; para tailnet se usa TLS de Tailscale Serve en la entrada.
- [La expiración del cache y el purgado son políticas destructivas] → usar retenciones configurables, borrar solo eventos entregados y conservar volúmenes durante rollback.
- [Los tokens ntfy conceden todos los permisos del usuario] → crear un usuario dedicado al relay con escritura en un único tópico y sin rol administrador.
- [La configuración de referencia es de un usuario] → documentar el límite; una distribución multiusuario requeriría ampliar el mapeo de tópicos del relay en una tarea aparte.

## Migration Plan

1. Copiar `.env.example` a `.env`, crear hashes de contraseña y tokens locales con el CLI de la versión ntfy fijada, y revisar que `.env` no se añade a Git.
2. Ejecutar el script de smoke test, que construye y arranca solo la pila local, y confirmar el evento y las denegaciones antes de configurar cualquier servicio real.
3. Para rollback, detener la pila sin borrar los volúmenes persistentes y restaurar el tag anterior del relay/ntfy. Si la versión ntfy cambió el esquema de datos, restaurar también la copia previa de sus volúmenes.
4. Cualquier enlace con Radarr, Sonarr o Tailscale del homelab se realiza manualmente por el operador, después de revisar esta configuración; no forma parte del arranque predeterminado.
