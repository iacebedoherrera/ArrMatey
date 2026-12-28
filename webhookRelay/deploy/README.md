# Despliegue privado de webhookRelay y FCM

La pila Compose conserva webhookRelay, sus webhooks Radarr/Sonarr y el registro FCM. Ya no inicia ntfy ni configura ACL o tópicos ntfy. Incluye un proxy Squid con lista permitida para los dos endpoints HTTPS de Google que usa FCM. No configura Proxmox, servicios *arr, Tailscale, DNS, el firewall del host ni certificados del homelab.

## Configuración y secretos

1. Copia .env.example a .env y usa credenciales de prueba independientes para cada instancia.
2. Genera FCM_INSTALLATION_ENROLLMENT_KEY y FCM_TOKEN_ENCRYPTION_KEY como valores aleatorios de 32 bytes en los formatos indicados.
3. Monta el JSON de cuenta de servicio desde una ruta protegida fuera del repositorio y del contexto de build. FCM_SERVICE_ACCOUNT_FILE señala el fichero del host; Compose lo monta en solo lectura en /run/secrets/fcm-service-account.json. El proceso corre como UID 10001 y debe poder leer el fichero dentro del contenedor. Con Docker rootful en Linux, puede asignarse al UID/GID 10001 y dejarlo en modo 0400; ajusta esos IDs si Docker usa user namespaces. Compose monta el secreto basado en fichero como bind mount y no aplica sus opciones uid/gid/mode.
4. Guarda una copia protegida de FCM_TOKEN_ENCRYPTION_KEY fuera del volumen SQLite. No la cambies sin una migración de los tokens guardados.
5. Concede a la cuenta de servicio solo el acceso FCM necesario. No copies valores a documentación, capturas, logs o argumentos de proceso.

Las variables de Radarr/Sonarr deben coincidir con WEBHOOK_INSTANCES. El fichero de ejemplo muestra una instancia de cada servicio. El proceso relay usa Basic Auth para cada webhook y no publica directamente un puerto del host.

## Arrancar y probar

Desde la raíz del repositorio:

    bash webhookRelay/deploy/scripts/smoke-test.sh

El script construye el relay, inicia Compose y comprueba:

- salud del endpoint /health/live por HTTPS;
- presencia de /fcm/installations a través de Caddy mediante un rechazo 401 sin credenciales;
- rechazo 401 de webhooks sin credenciales o con credenciales incorrectas;
- aceptación y normalización de fixtures autenticados de Radarr y Sonarr.

El smoke test no registra instalaciones ni publica a FCM. En CI usa una cuenta de servicio sintética y no configura destinos activos. Su resultado no acredita aceptación HTTP de FCM ni recepción en un teléfono; tampoco sustituye la matriz física de AR-29.

## Red y acceso

Caddy publica HTTPS en 127.0.0.1:18443 y el proxy HTTP de Tailscale Serve en 127.0.0.1:18080. Revisa tailscale serve status antes de integrarlo en un tailnet y configura Serve manualmente si procede. No ejecutes Tailscale Funnel.

Caddy reenvía /health/live, /webhooks/* y /fcm/installations al relay. webhookRelay permanece solo en la red `integration`, marcada `internal`. El servicio `fcm-egress-proxy` une esa red con `fcm-egress`; la JVM del relay usa ese proxy para HTTP/HTTPS. Squid acepta únicamente `CONNECT` al puerto 443 para `fcm.googleapis.com` y `oauth2.googleapis.com`, y rechaza otros destinos y direcciones privadas. No se publica el puerto del proxy en el host.

La lista permitida de Squid limita los destinos por nombre, pero Compose no instala reglas en el firewall del homelab. El operador confirma que el relay FCM está desplegado y funcionando. No se proporcionó una exportación de las reglas del firewall del host; esta confirmación registra el funcionamiento de la ruta desplegada sin atribuir al host reglas que no se han documentado aquí.

## Salud y retención

Comprueba el estado de los servicios:

    docker compose --project-directory webhookRelay/deploy --env-file webhookRelay/deploy/.env --file webhookRelay/deploy/compose.yaml ps
    curl --cacert webhookRelay/deploy/runtime/caddy-root.crt https://localhost:18443/health/live

/health/live confirma que el relay responde, no que FCM acepte solicitudes ni que el móvil reciba avisos. Para validar entrega, correlaciona un evento de prueba desde Radarr/Sonarr con su estado en el relay y observa la notificación en el dispositivo. Registra por separado cualquier respuesta de transporte y cualquier recepción del teléfono.

El relay purga cada hora eventos accepted_by_transport con más de WEBHOOK_EVENT_RETENTION_DAYS (30 días por defecto). Conserva pendientes y failed_final para reintento o diagnóstico. SQLite también contiene tokens FCM cifrados; conserva su clave de cifrado en un gestor protegido.

## Rollback y limpieza del servicio anterior

Antes del corte operativo:

1. Registra las versiones instaladas de ArrMatey y confirma con el operador qué versiones todavía dependen de ntfy; fija la ventana de rollback antes del cambio.
2. Guarda una copia protegida de la configuración desplegada, SQLite y credenciales FCM. Conserva temporalmente la configuración Compose anterior, los volúmenes ntfy y sus credenciales durante la ventana acordada.
3. Comprueba en un despliegue con salida FCM autorizada la salud del relay, webhooks y entrega observada a una instalación.
4. Si hay una regresión durante la ventana, detén la versión nueva sin borrar volúmenes y restaura la revisión, Compose y configuración anteriores. Los eventos que FCM ya aceptó no vuelven automáticamente al outbox.
5. Cuando todas las instalaciones activas se hayan migrado y el operador confirme el rollback aplicable (ventana acordada o actualización correctiva), el operador identifica en el host y gestor de secretos las variables NTFY_*, tokens, hashes, ACL, tópicos y volúmenes antiguos. Los elimina allí sin imprimir sus valores y verifica que quedan intactos FCM_TOKEN_ENCRYPTION_KEY, las credenciales FCM y relay-data.
6. La migración Android copia y confirma primero el ledger antiguo, luego vacía private_ntfy_notifications y borra la clave ArrMateyNtfyReadToken. backup_rules y data_extraction_rules mantienen excluida la preferencia legacy.

Este cambio actualiza los archivos versionados; no modifica el host del homelab, no detiene un contenedor remoto ni entra en un gestor de secretos externo. La confirmación del operador sobre la retirada real de esos recursos consta en la sección siguiente.

## Confirmación operativa de AR-33

El 28-12-2026, el operador confirmó que todas las instalaciones activas de ArrMatey recibieron la actualización FCM, que el relay está desplegado y funcionando, y que el servicio privado ntfy y sus ACL, tópicos, tokens y secretos se retiraron. No hay un inventario detallado de versiones ni se facilitó la fecha exacta de la limpieza. El rollback se aplicará mediante una actualización posterior de ArrMatey; no se indicó una ventana temporal separada. Esta nota registra la confirmación del operador y no añade logs, versiones ni valores secretos.
