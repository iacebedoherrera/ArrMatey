# Entorno privado de ntfy y webhookRelay

Esta pila local demuestra el flujo Radarr → `webhookRelay` → ntfy o FCM, según `NOTIFICATION_TRANSPORT`. No configura Proxmox, servicios *arr, Tailscale, DNS, firewall ni certificados del homelab. Solo publica puertos del host en loopback y no usa Tailscale Funnel.

## Preparar secretos de prueba

1. Copia `.env.example` a `.env` y sustituye los valores `REPLACE_*` por credenciales de prueba. `.env` y los datos de ejecución están ignorados por Git.
2. Genera dos hashes de contraseña para ntfy con la versión fijada:

   ```bash
   docker run --rm -it binwiederhier/ntfy:v2.38.4 user hash
   ```

3. Genera dos tokens con el CLI fijado y reemplaza los valores de `NTFY_RELAY_TOKEN`, `NTFY_SUBSCRIBER_TOKEN` y `NTFY_AUTH_TOKENS`:

   ```bash
   docker run --rm binwiederhier/ntfy:v2.38.4 token generate
   ```

   Cada token generado comienza por `tk_` y tiene 32 caracteres en total. Mantén entre comillas simples `NTFY_AUTH_USERS` en `.env`; así se preservan los `$` del hash bcrypt.
4. Mantén `NTFY_AUTH_DEFAULT_ACCESS=deny-all` (lo define Compose), `NTFY_AUTH_ACCESS` y `NTFY_AUTH_TOKENS` con el patrón del ejemplo. El usuario `webhook-relay` solo puede escribir en `arrmatey-ivan`; `ivan` solo puede leer su tópico. Los tokens ntfy heredan todos los permisos de su usuario, por lo que el relay no debe usar una cuenta administradora.
5. Cambia `NTFY_TOPIC` y los usuarios ACL para el destinatario de prueba. La configuración actual de `webhookRelay` publica a un tópico por instancia de despliegue; para otro usuario crea otro proyecto Compose y otro tópico.

No pongas contraseñas, hashes ni tokens reales en este archivo versionado ni en fixtures. Usa exclusivamente credenciales aisladas de prueba.

## Registro FCM opcional

El ejemplo deja `NOTIFICATION_TRANSPORT=ntfy`. Para activar FCM en un entorno autorizado, configura:

- `FCM_INSTALLATION_ENROLLMENT_KEY`: 32 bytes aleatorios codificados en base64url.
- `FCM_TOKEN_ENCRYPTION_KEY`: 32 bytes aleatorios codificados en Base64.
- `FCM_PROJECT_ID`: ID del proyecto Firebase de prueba.
- `FCM_SERVICE_ACCOUNT_FILE`: ruta absoluta del JSON de cuenta de servicio, fuera del repositorio y del contexto de build.
- `NOTIFICATION_TRANSPORT=fcm`.

Genera cada valor con un generador criptográfico para obtener 32 bytes. Configúralos mediante un gestor de secretos o en el `.env` local ignorado por Git; no los incluyas en el repositorio, fixtures, logs ni capturas. Guarda una copia protegida de la clave AES fuera del volumen SQLite. Se puede rotar la clave de alta sustituyendo el valor y reiniciando el relay: las instalaciones existentes usan credenciales individuales y no dependen de ella. No sustituyas la clave AES hasta disponer de una migración para volver a cifrar los tokens; la versión actual no puede rotarla sin volver ilegibles los tokens existentes. El proxy TLS expone `/fcm/installations` y `/fcm/installations/*` al relay. Sin ambas claves, la API responde `503`; con una configuración incompleta, el relay falla al arrancar. El smoke test actual valida webhooks y ntfy, no hace altas FCM ni envía avisos FCM.

## Arrancar y probar

Desde la raíz del repositorio:

```bash
bash webhookRelay/deploy/scripts/smoke-test.sh
```

El script construye la imagen JVM, inicia los servicios, confía solo para la prueba en la CA local de Caddy y comprueba:

- `GET /health/live` del receptor y `/v1/health` de ntfy por HTTPS;
- rechazo `401` de un webhook sin credenciales;
- aceptación `202` de un fixture Radarr autenticado;
- rechazo de lectura anónima del tópico y disponibilidad del evento para el token lector.

El smoke test usa un `downloadId` único para que las ejecuciones repetidas no confundan deduplicación con fallo. Solo usa el fixture de este repositorio y el ntfy local.

En GitHub Actions, `create-ci-env.sh` genera credenciales aleatorias de un solo uso y ejecuta el mismo smoke test sin secretos almacenados en el repositorio.

## Secretos FCM

El cliente FCM HTTP v1 se prueba con un servidor local y un proveedor OAuth falso; las pruebas normales no necesitan una cuenta Firebase. El transporte se conecta al store protegido de instalaciones del relay y solo envía a destinos activos.

`NOTIFICATION_TRANSPORT=ntfy` sigue siendo el valor de ejemplo y permite rollback. Para FCM, provisiona el JSON de cuenta de servicio fuera del repositorio y del contexto de Docker. En el `.env` local ignorado, asigna su ruta host a `FCM_SERVICE_ACCOUNT_FILE`, `FCM_PROJECT_ID` al proyecto destino y `GOOGLE_APPLICATION_CREDENTIALS=/run/secrets/fcm-service-account.json`. Compose monta el fichero de cuenta de servicio en esa ruta, en solo lectura. El proceso corre como UID 10001; limita el fichero en el host para que ese usuario pueda leerlo y ningún otro usuario del servicio tenga acceso. No copies el JSON a `.env`, a una carpeta bajo el contexto de build, ni a argumentos, logs o recursos Android. Git y Docker ignoran los patrones comunes de claves de cuenta de servicio.

Para un ensayo físico, usa una cuenta y un proyecto Firebase de prueba, y una instalación registrada con ArrMatey. No uses un token FCM pegado a la configuración como sustituto del registro seguro. Rota el secreto en el gestor de secretos y reinicia el servicio; no crees ni guardes una copia nueva dentro del repositorio.

## Acceso privado y TLS

Compose limita los dos puertos a `127.0.0.1`: `18443` ofrece TLS con una CA local para el smoke test, y `18080` expone el proxy HTTP solo en loopback para que Tailscale Serve pueda terminar TLS. ntfy y el relay solo usan la red interna `integration`; Caddy conecta esa red con `edge`, una bridge privada de Compose para publicar sus dos puertos locales. ntfy y el relay no publican puertos propios.

Cuando el operador decida integrar este entorno en un tailnet existente, puede revisar primero `tailscale serve status` y configurar manualmente `tailscale serve 18080` en el host Docker. Serve ofrece HTTPS solo dentro del tailnet; no ejecutes `tailscale funnel`. Esta tarea no aplica esa configuración ni enlaza Radarr/Sonarr reales. El acceso seguirá sujeto a las ACL del tailnet y a la autenticación Basic de `webhookRelay` o la ACL de ntfy.

## Salud, caché y retención

Compose informa ntfy y el relay como saludables mediante `GET /v1/health` y `/health/live`. Para comprobarlo manualmente después de ejecutar el smoke test:

```bash
docker compose --project-directory webhookRelay/deploy \
  --env-file webhookRelay/deploy/.env \
  --file webhookRelay/deploy/compose.yaml ps
curl --cacert webhookRelay/deploy/runtime/caddy-root.crt https://localhost:18443/health/live
curl --cacert webhookRelay/deploy/runtime/caddy-root.crt https://localhost:18443/v1/health
```

ntfy guarda mensajes en SQLite durante 72 horas por defecto (`NTFY_CACHE_DURATION`). El relay purga cada hora eventos `accepted_by_transport` con más de 30 días (`WEBHOOK_EVENT_RETENTION_DAYS`); mantiene pendientes y fallidos para reintento o diagnóstico. Esa aceptación solo acredita la respuesta satisfactoria del transporte seleccionado, no la recepción en Android.

## Rollback

Antes de cambiar tags o código, detén la pila y guarda una copia de los volúmenes persistentes y de `.env`. Para detenerla:

```bash
docker compose --project-directory webhookRelay/deploy \
  --env-file webhookRelay/deploy/.env \
  --file webhookRelay/deploy/compose.yaml down
```

`down` conserva los volúmenes; no añadas `-v`. Cambia `NOTIFICATION_TRANSPORT=ntfy` y reinicia con las variables ntfy conservadas. Para volver a la revisión anterior, restaura también el tag de ntfy que se probó antes y ejecuta `bash webhookRelay/deploy/scripts/smoke-test.sh`. Los eventos que FCM ya aceptó no vuelven automáticamente al outbox; los que sigan pendientes se procesarán con ntfy. Si la versión ntfy modificó el esquema de sus datos, restaura primero la copia de los volúmenes previa a la actualización.
