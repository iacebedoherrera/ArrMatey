# Tasks

## 1. Retención del relay

- [x] 1.1 Añadir retención configurable de 30 días por defecto y purga solo de eventos entregados; verificar con pruebas SQLite que pendientes y fallidos permanecen.
- [x] 1.2 Documentar configuración y límites en `webhookRelay/README.md`; verificar con `./gradlew :webhookRelay:test :webhookRelay:spotlessCheck`.

## 2. Pila reproducible

- [x] 2.1 Añadir imagen JVM y Compose para ntfy, relay y proxy TLS; comprobar tags fijados, red interna y puertos de host ligados a loopback con `docker compose config`.
- [x] 2.2 Añadir ejemplo de entorno sin secretos, ACL de denegación, tópico por usuario, caché de 72 horas y healthchecks; verificar que la composición falla de forma explícita si faltan credenciales.

## 3. Verificación y operación

- [x] 3.1 Añadir y ejecutar un smoke test TLS que demuestre evento autenticado recibido/publicado, rechazo del webhook inválido y rechazo de lectura ntfy no autorizada.
- [x] 3.2 Documentar validación de salud, acceso opcional por Tailscale Serve sin Funnel y rollback conservando volúmenes; revisar que el arranque por defecto no aplica configuración externa.
- [x] 3.3 Registrar en Jira decisiones, resultados reales, limitaciones y referencia al commit/PR; mantener el estado de AR-11 alineado con Kandev y no marcarlo completado si falta una prueba de aceptación.
