# notification-transport-retirement Specification

## Purpose

Define la puerta de aceptación y la retirada operativa de ntfy sin perder el ingreso de webhooks, la entrega FCM ni el estado de notificaciones de ArrMatey.

## Requirements

### Requirement: La aceptación de FCM precede a la retirada de ntfy

AR-33 SHALL conservar ntfy hasta que AR-29 acepte una versión instalable con entrega E2E desde Radarr y Sonarr. La evidencia SHALL cubrir los límites de entrega y recepción en el móvil. Una respuesta HTTP de FCM SHALL NOT demostrar recepción por sí sola; la documentación SHALL distinguir la confirmación del responsable de los logs, IDs o métricas no aportados.

#### Scenario: AR-29 sigue bloqueada o incompleta

- **WHEN** la evidencia de cualquier dimensión de AR-29 falta, no es reproducible o solo demuestra aceptación HTTP
- **THEN** el código y despliegue ntfy permanecen activos, no se borran credenciales y los criterios dependientes de AR-29 siguen pendientes

#### Scenario: AR-29 documenta la matriz completa

- **WHEN** AR-29 registra foreground/background, permisos y preferencias, reconexión, duplicados, TTL, Doze, force-stop y recepción observada en el teléfono para una versión instalable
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

webhookRelay SHALL enrutar HTTPS de FCM y OAuth por un proxy dedicado. El proxy SHALL permitir CONNECT solo en el puerto 443 a los dos hosts de Google, SHALL rechazar otros destinos y direcciones privadas y SHALL no publicar un puerto en el host. El operador SHALL comprobar que webhookRelay no tiene salida directa.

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

Antes de deshabilitar ntfy, el despliegue SHALL documentar salud de webhookRelay, webhooks y FCM, rollback, persistencia y ubicación de secretos/volúmenes. La limpieza exclusiva de ntfy SHALL ocurrir tras la aceptación de AR-29 y la confirmación de que todas las instalaciones activas migraron. Si el rollback se hará mediante una actualización correctiva, no SHALL requerirse una ventana temporal separada. La documentación y los logs SHALL NOT incluir valores secretos.

#### Scenario: Procedimiento de corte revisable

- **WHEN** el operador revisa el procedimiento antes de apagar ntfy
- **THEN** puede verificar la salud de la ruta FCM, restaurar la versión y configuración anteriores y saber qué credenciales y volúmenes siguen disponibles

#### Scenario: Cierre de limpieza

- **WHEN** AR-29 está aceptada, todas las instalaciones activas migraron y el operador confirmó el rollback aplicable
- **THEN** el operador puede retirar los secretos y datos exclusivos de ntfy sin modificar credenciales FCM, datos del relay ni preferencias conservadas
