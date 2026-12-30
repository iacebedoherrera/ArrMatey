# Design

## Context

El relay actual es un servicio JVM de una sola instalación: autentica webhooks de Radarr/Sonarr y guarda eventos en SQLite. No tiene cuentas, sesiones ni API de administración. Android ya consulta FCM en Developer settings y tiene un almacén de credenciales cifradas con Android Keystore, pero no declara un `FirebaseMessagingService` de producción ni agenda el alta del token. Véanse `proposal.md` y `specs/fcm-installations/spec.md` para motivación y contrato.

## Goals / Non-Goals

**Goals:**

- Delimitar la inscripción a la persona propietaria de una instancia del relay y a credenciales individuales por instalación.
- Impedir que el token FCM permita autenticarse o leer destinos.
- Mantener la renovación y la revocación seguras aunque la red falle.
- Conservar el transporte ntfy actual mientras AM-30 integra el envío FCM.

**Non-Goals:**

- Añadir cuentas multiusuario, OAuth, gestión de identidades o una interfaz para enumerar tokens.
- Enviar avisos FCM ni retirar ntfy; el publicador se integra en AR-31.
- Revocar una instalación desde el servidor solo porque Android haya desinstalado la app; el sistema operativo no garantiza un callback de desinstalación.

## Decisions

1. **Alta del propietario y gestión por instalación.** `POST /fcm/installations` acepta el secreto `FCM_INSTALLATION_ENROLLMENT_KEY` en Bearer y un ID aleatorio, una credencial de gestión aleatoria y el token en el cuerpo JSON. Android cifra y persiste el ID y la credencial antes de enviar el alta. El relay crea el ID solo si no existe; ante un reintento con el mismo par verifica el hash y reemplaza el token en esa instalación, de modo que una respuesta perdida no duplica destinos. Nunca devuelve token ni credencial. `PUT /fcm/installations/{id}` reemplaza el token y `DELETE /fcm/installations/{id}` lo revoca, ambos autenticados con la credencial individual. Si se solicita retirar un alta aún pendiente, Android primero completa de forma idempotente el alta y después la revoca; así un DELETE no puede adelantarse a un POST retrasado. No hay endpoint HTTP para listar, consultar ni transferir tokens. Un proveedor OAuth no se elige porque este repositorio no tiene servicio de identidad; cada relay se considera de un único propietario.

2. **Secretos aleatorios con hash y comparación constante.** Android genera IDs UUID y credenciales de gestión de 256 bits; el relay almacena SHA-256 de las credenciales y compara digests con `MessageDigest.isEqual`. La clave de alta vive solo en la configuración del proceso y en Keystore mientras el primer POST no se confirme; tras una respuesta 2xx se borra del dispositivo. Un secreto de instalación perdido no se puede recuperar: la persona propietaria debe retirar el registro desde el dispositivo autorizado.

3. **Cifrado autenticado en SQLite.** Cada token se cifra con AES-256-GCM y un nonce aleatorio. `FCM_TOKEN_ENCRYPTION_KEY` contiene una clave de 32 bytes codificada en Base64 y se inyecta por el gestor de secretos. SQLite guarda ciphertext, nonce y hash de credencial; el relay descifra tokens solo mediante una operación interna para el publicador futuro. Las rutas públicas nunca los leen ni los serializan. Si la clave falta o está mal formada, la función FCM queda deshabilitada/rechaza sus solicitudes sin afectar webhooks ni ntfy.

4. **Trabajo de Android que consulta el token vigente.** El servicio de Firebase solo agenda trabajo único. El worker obtiene el token actual de Firebase cuando se ejecuta y no lo pone en datos, URI ni logs de WorkManager. Usa TLS fuera de loopback y reintenta fallos transitorios con backoff. Al iniciar la app se agenda una sincronización para recuperar callbacks perdidos. Antes del primer POST se guardan en Keystore el ID y la credencial aleatorios junto con la clave de propietario; los reintentos conservan el mismo par. Tras un 2xx se borra la clave del propietario y queda la credencial individual cifrada.

5. **Desconexión persistente y no competitiva.** La retirada marca primero una revocación pendiente en el almacén Android y agenda el worker. Si el primer alta aún no se confirmó, el worker reenvía el mismo alta idempotente y después lo revoca; si ya estaba activo, envía directamente DELETE. Solo tras una confirmación remota se borran la identidad y las credenciales; los errores conservan el estado cifrado y se reintentan. El usuario debe retirar la instalación desde ajustes antes de desinstalarla, ya que Android no ofrece un callback fiable de desinstalación.

6. **Ajustes de transporte separados del diagnóstico.** La URL del relay y la clave de inscripción se configuran en ajustes de notificaciones. Developer settings conserva la lectura/copia manual para diagnóstico y aclara que no forma parte del alta automática. El cliente no permite HTTP salvo loopback y el despliegue conserva terminación TLS en el proxy documentado.

## Risks / Trade-offs

- **Filtración de la clave de propietario →** permitiría inscribir destinos nuevos en ese relay; no expone credenciales de instalaciones ya creadas ni ofrece lectura HTTP de tokens. Mantenerla fuera de Git y logs, guardarla en Android Keystore y rotarla en el entorno.
- **Pérdida de la clave AES →** los tokens persistidos no se podrán descifrar; respaldar la clave separada de SQLite mediante el gestor de secretos.
- **Rotación de la clave AES →** cambiar `FCM_TOKEN_ENCRYPTION_KEY` sin migrar SQLite vuelve ilegibles los tokens. La versión actual exige mantenerla estable; una rotación requiere una migración offline de re cifrado que queda fuera de este cambio.
- **Revocación tras desinstalar la app →** no existe notificación Android fiable para completar el desregistro. Documentar la retirada antes de desinstalar y hacer que el sender trate errores permanentes de FCM como destino inválido cuando AR-31 lo implemente.
- **Cambio de URL mientras existe una instalación →** podría dejar una credencial vinculada al relay anterior. La UI exigirá completar la desconexión antes de cambiar el destino.
- **Relay sin FCM configurado →** alta no disponible; la app mantiene el transporte ntfy y no bloquea la recepción actual.

## Migration Plan

1. Desplegar la versión compatible del relay con `FCM_INSTALLATION_ENROLLMENT_KEY` y una clave AES-256 aleatoria en `FCM_TOKEN_ENCRYPTION_KEY`, sin retirar configuración ntfy ni webhooks existentes.
2. Configurar el endpoint TLS y la clave de inscripción en la app; cada instalación se crea de forma independiente.
3. Validar alta, rotación y revocación con tokens sintéticos en tests. La validación física necesita un proyecto Firebase de producción configurado para el package de release; no se usarán tokens reales en artefactos ni registros.
4. Para rollback, detener nuevas altas y dejar las claves del relay disponibles hasta retirar instalaciones. Los cambios de esquema son aditivos y los webhooks/outbox actuales siguen operativos.

## Open Questions

- La verificación de entrega real con Firebase depende de la configuración local del proyecto y de credenciales de despliegue que no forman parte del repositorio; la aceptación de API y persistencia se verifica con tests JVM.
