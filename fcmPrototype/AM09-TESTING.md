# AM-09: envío sintético FCM (prototipo aislado)

Este procedimiento manda **un único mensaje** FCM data-only al prototipo Android `com.dnfapps.arrmatey.fcmprototype`. No modifica el sender/receptor de la app ArrMatey normal, no usa webhooks ni homelab y no es una prueba de transporte en un dispositivo. Iván ejecuta manualmente los pasos Android; no automatizar instalación ni envío desde CI.

## Qué había y qué se añade

El módulo `:fcmPrototype` ya tenía un `FirebaseMessagingService`, validador de `schema=am09.fcm.synthetic.v1` y `event_id`, una notificación local de prueba y tests unitarios del parser. La pantalla inicial no mostraba ni recuperaba el token. Se añade presentación/copia local del token (sin `Log`, `println` ni registro de su valor), y `tools/send_synthetic_fcm.py`, un emisor de una sola petición al endpoint oficial HTTP v1. El cuerpo solo contiene `message.token`, `message.data` y opciones Android; **no** incluye `notification` ni texto visible enviado por FCM. La notificación local la publica el prototipo al aceptar el envelope.

## Requisitos/configuración local — Iván

1. En Firebase/GCP, usar un proyecto de **prueba** y registrar en él una app Android cuyo application ID sea exactamente `com.dnfapps.arrmatey.fcmprototype`. Habilitar Firebase Cloud Messaging API en el proyecto. El mismo proyecto debe corresponder al `google-services.json` y al endpoint de envío.
2. Descargar ese `google-services.json` de prueba y colocarlo como `fcmPrototype/google-services.json` en la copia local del repo. `.gitignore` ya excluye tanto este archivo como el de raíz; **no** quitar la exclusión, no versionarlo ni compartirlo por chat. El plugin Google Services solo se aplica al módulo si el archivo existe.
3. En una estación local con Android/Gradle y Python 3, construir el prototipo. No usar credenciales de firma de release:

   ```bash
   ./gradlew :fcmPrototype:testDebugUnitTest :fcmPrototype:assembleDebug
   ```

4. Instalar y abrir el APK `fcmPrototype/build/outputs/apk/debug/fcmPrototype-debug.apk` manualmente en el teléfono de Iván. Conceder permiso de notificaciones si Android lo solicita. La pantalla obtiene el token FCM, lo muestra solo localmente y ofrece **Copiar token**. El token es una credencial de direccionamiento sensible: no pegarlo en issue/PR/chat, logs, capturas públicas ni historial de shell; usarlo únicamente en el prompt oculto del script y después borrarlo del portapapeles.
5. En una estación local, autenticar `gcloud` con una identidad autorizada para enviar FCM al proyecto de prueba (por ejemplo, con permiso `cloudmessaging.messages.create`), sin claves JSON descargadas ni secretos en el repositorio:

   ```bash
   gcloud auth login
   ```

   Ejecutar desde la raíz del repo. `--project` recibe el ID público del proyecto Firebase/GCP, no una credencial. El script pide el token del teléfono mediante entrada oculta, genera un `event_id` aleatorio y hace una sola petición. No reintenta automáticamente ni imprime el token del dispositivo u OAuth:

   ```bash
   python3 fcmPrototype/tools/send_synthetic_fcm.py --project ID_DEL_PROYECTO_DE_PRUEBA
   ```

6. Si FCM acepta la petición, el script imprime `event_id` y el nombre de mensaje devuelto. En el teléfono verificar que llegó la notificación local de prueba. Registrar manualmente hora de envío/recepción y resultado sin copiar el token. La aceptación del endpoint no demuestra entrega al dispositivo.

El payload equivalente es `data: {schema: "am09.fcm.synthetic.v1", event_id: "<id-unico>"}` con prioridad Android high y TTL explícito de `60s`. El TTL es una condición configurada para este intento, **no** una confirmación experimental del comportamiento/expiración real del dispositivo. No ejecutar el script hasta tener el proyecto de prueba configurado y la autorización local.

## Diagnóstico / límites

- Si falta `fcmPrototype/google-services.json`, el build puede completar, pero Firebase Messaging no tendrá configuración de proyecto y el token no se obtendrá. La pantalla lo indicará; hace falta el archivo local registrado para el package indicado.
- Error de autenticación/permisos (HTTP 401/403): Iván debe revisar su cuenta activa de `gcloud`, API habilitada y permiso para enviar al proyecto. No colocar service account, access token ni token FCM en el repo/chat.
- Token/proyecto no coincidentes o token inválido suelen resultar en error de destino; verificar que la app prototipo y el sender usan el mismo proyecto Firebase. El script solo hace un intento y termina con error, no reenvía.
- No se hicieron instalación ni pruebas físicas en este trabajo. No se declaran medidas ni resultados para latencia normal, Wi-Fi frente a datos, TTL o deduplicación. Batería prolongada queda fuera por decisión del propietario.

## Checklist de Iván (a completar tras pruebas manuales)

- [ ] Añadir localmente `fcmPrototype/google-services.json` de Firebase de prueba; confirmar package `com.dnfapps.arrmatey.fcmprototype` y mantenerlo fuera de Git.
- [ ] Revisar `git status --ignored` para comprobar que el JSON está ignorado antes de publicar cambios.
- [ ] Construir APK y ejecutar unit tests del módulo; instalar/abrirlo manualmente y conceder permiso de notificación.
- [ ] Copiar token en el teléfono; enviarlo solo al prompt oculto del script usando `gcloud` local autorizado; confirmar aceptación FCM y recepción de la notificación. Anotar hora, `event_id` y evidencia sin token.
- [ ] Ejecutar y documentar por separado las pruebas de latencia normal, Wi-Fi/datos, TTL/expiración y duplicación. No inferirlas de la aceptación del mensaje.
- [ ] Tras compartir resultados, eliminar token del portapapeles; si el token quedó expuesto, invalidarlo/rotarlo reinstalando o renovando el token de la app según corresponda.
