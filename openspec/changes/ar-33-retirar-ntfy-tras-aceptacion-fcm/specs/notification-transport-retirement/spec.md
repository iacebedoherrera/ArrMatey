# Spec Delta

## Purpose

Define la puerta de aceptación y la retirada operativa de ntfy sin perder el ingreso de webhooks, la entrega FCM ni el estado de notificaciones de ArrMatey.

## ADDED Requirements

### Requirement: La aceptación de FCM precede a la retirada de ntfy

AR-33 SHALL conservar el transporte y las credenciales ntfy activas hasta que AR-29 documente la aceptación de una versión instalable de ArrMatey con entrega de extremo a extremo desde Radarr y Sonarr. El registro SHALL confirmar foreground/background, permisos y preferencias, reconexión, duplicados, TTL, Doze, force-stop y recepción observada en el dispositivo. Una respuesta HTTP satisfactoria de FCM por sí sola SHALL NOT demostrar recepción en el móvil ni permitir la retirada. La documentación SHALL distinguir la confirmación directa del responsable de los logs, IDs o métricas que no se hayan adjuntado.

#### Scenario: AR-29 sigue bloqueada o incompleta

- **WHEN** la evidencia de cualquier dimensión de AR-29 falta, no es reproducible o solo demuestra aceptación HTTP
- **THEN** el código y despliegue ntfy permanecen activos, no se borran credenciales y los criterios dependientes de AR-29 siguen pendientes

#### Scenario: AR-29 documenta la matriz completa

- **WHEN** AR-29 registra que el responsable completó satisfactoriamente la matriz de entrega E2E desde Radarr y Sonarr en una versión instalable, incluida la recepción en el teléfono
- **THEN** AR-33 puede comenzar la retirada con rollback y limpieza documentados

### Requirement: La retirada conserva la ruta de webhook y el relay FCM

Tras abrirse la puerta de aceptación, el despliegue SHALL retirar el contenedor y las rutas exclusivas de ntfy, pero SHALL conservar webhookRelay, autenticación, almacenamiento/outbox, health y webhooks de Radarr y Sonarr, junto con el registro y la publicación a instalaciones FCM activas. La ruta de proxy SHALL enviar cada endpoint conservado al relay sin depender del namespace de red de ntfy.

#### Scenario: Radarr y Sonarr publican después de retirar ntfy

- **WHEN** una instancia Radarr o Sonarr configurada envía un webhook autenticado al relay desplegado sin ntfy
- **THEN** el relay conserva y normaliza el evento, y su salida es FCM para instalaciones activas

#### Scenario: Endpoint FCM de instalación tras cambiar la red

- **WHEN** ArrMatey registra, renueva o revoca una instalación a través del proxy privado
- **THEN** Caddy alcanza la ruta FCM del relay y no requiere un contenedor ntfy

### Requirement: La salida de FCM se limita mediante un proxy allowlist

webhookRelay SHALL permanecer en una red sin salida directa. El despliegue SHALL enrutar sus solicitudes HTTPS de FCM y OAuth por un proxy dedicado que SHALL permitir CONNECT solo en el puerto 443 a `fcm.googleapis.com` y `oauth2.googleapis.com`, SHALL rechazar otros destinos y direcciones privadas, y SHALL no publicar el proxy en el host. Antes de validar la entrega FCM del despliegue, el operador SHALL comprobar en el host que webhookRelay no tiene salida directa y que el proxy es la única ruta de egress habilitada para el relay.

#### Scenario: Solo FCM y OAuth pueden atravesar el proxy

- **WHEN** webhookRelay solicita FCM/OAuth u otro destino mediante el proxy
- **THEN** solo se establece el túnel TLS para los dos hosts permitidos y el resto se rechaza

#### Scenario: Firewall del host aún no validado

- **WHEN** la ACL del proxy está versionada pero el operador no ha comprobado el firewall del host
- **THEN** el despliegue no se considera validado y AR-33 permanece abierto

### Requirement: La retirada conserva preferencias y deduplicación de Android

La migración SHALL conservar preferencias por instancia y categoría, historial, permiso POST_NOTIFICATIONS, canales estables y el ledger duradero de deduplicación. Antes de borrar la preferencia privada legacy de ntfy, la aplicación SHALL copiar y confirmar su ledger al almacenamiento vigente. La retirada SHALL conservar los workers FCM y WorkManager mientras formen parte de su recepción o registro.

#### Scenario: Actualización desde una instalación con ledger ntfy

- **WHEN** ArrMatey inicia una versión posterior a la retirada con registros de deduplicación en private_ntfy_notifications
- **THEN** confirma esos registros en el ledger vigente antes de eliminar el token, cursor y configuración ntfy legacy

#### Scenario: FCM recibe un evento con preferencias existentes

- **WHEN** llega un evento FCM válido a una instalación actualizada
- **THEN** la aplicación aplica las preferencias existentes, respeta permiso/canal y no vuelve a avisar de un eventId ya completado

### Requirement: La salud, el rollback y la limpieza preceden al corte

Antes de deshabilitar ntfy, el despliegue SHALL documentar comprobaciones de salud de webhookRelay, webhooks y FCM, rollback de aplicación y servicio, persistencia y límites de datos, versiones cliente dependientes y ubicación de secretos/volúmenes. La limpieza de credenciales, ACL, tópicos, tokens y datos exclusivos de ntfy SHALL ocurrir solo después de la aceptación de AR-29 y del cierre de la ventana de rollback acordada. La documentación y los logs SHALL NOT incluir valores secretos.

#### Scenario: Procedimiento de corte revisable

- **WHEN** el operador revisa el procedimiento antes de apagar ntfy
- **THEN** puede verificar la salud de la ruta FCM, restaurar la versión y configuración anteriores y saber qué credenciales y volúmenes siguen disponibles

#### Scenario: Cierre de limpieza

- **WHEN** termina la ventana de rollback documentada y ninguna versión soportada depende de ntfy
- **THEN** el operador puede retirar los secretos y datos exclusivos de ntfy sin modificar credenciales FCM, datos del relay ni preferencias conservadas
