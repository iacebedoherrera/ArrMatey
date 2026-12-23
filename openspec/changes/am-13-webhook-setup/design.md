# Diseño

## Contexto

AM-10 desplegó `webhookRelay` y documenta `POST /webhooks/{source}/{instanceId}` con Basic Auth. AM-12 ya persiste `Instance.notificationRelayId`, con fallback al ID local de Room. La API de Radarr/Sonarr expone recursos Connect en `notification`, su esquema en `notification/schema` y una prueba no persistente en `notification/test`.

## Objetivos y límites

**Objetivos:**

- Evitar duplicados al repetir una configuración y detectar entradas creadas fuera de ArrMatey.
- Obtener consentimiento explícito antes de crear o modificar Connect mediante API.
- Dejar sin cambios las integraciones existentes al fallar la lectura, autorización, prueba o escritura.
- Desactivar de forma reversible y limitar el rollback destructivo a conexiones creadas por la app.

**Límites:**

- Solo Radarr 7.x y Sonarr 4.x; la guía puede usarse en modo manual sin API.
- El usuario proporciona la URL del relay y sus credenciales Basic Auth; ArrMatey no despliega el relay ni gestiona TLS o secretos del servidor.
- No se cambia una conexión de terceros aunque su URL coincida; se informa y se evita crear otra hacia el mismo endpoint.

## Decisiones

### API Connect y detección previa

Añadir operaciones `GET notification`, `GET notification/schema`, `POST notification/test`, `POST notification`, `PUT notification/{id}` y `DELETE notification/{id}` al contrato compartido implementado por Radarr y Sonarr. La creación parte de la plantilla `Webhook` devuelta por el esquema de la instancia, conserva sus campos requeridos y establece solo el destino y los triggers compatibles con AM-10; `onImportComplete` se habilita solo en Sonarr.

Antes de probar o escribir se consulta el listado de conexiones. Una URL de destino ya registrada se muestra como existente y no se sobrescribe ni se duplica. Errores de lectura o autorización terminan la operación antes de la escritura. La configuración requiere una acción de usuario y una confirmación específica que explique que se creará una entrada Connect.

### Propiedad y rollback

Guardar en preferencias privadas Android el ID de la entrada que respondió a una creación de ArrMatey, junto con el endpoint del servidor y el destino configurado. No inferir propiedad solo por el nombre. Para activar, desactivar o borrar, volver a leer el registro y comprobar ID, endpoint de servidor y URL de destino. Una entrada no identificada como propia nunca se elimina ni modifica. El borrado exige confirmación. Como Radarr/Sonarr no exponen un interruptor general `isEnabled` para notificaciones, desactivar pone a `false` los triggers admitidos y guarda localmente cuáles estaban activos; reactivar restaura esos triggers sin borrar la entrada. El registro local de restauración se escribe antes de desactivar para que un fallo al guardarlo no deje el webhook en un estado irreversible.

Si una creación remota termina pero falla el guardado local del ID, se informa del fallo parcial y no se borra nada. En la repetición, la detección de URL evita una segunda creación; la entrada queda como existente no administrada hasta que el usuario decida manualmente qué hacer.

### Guía y prueba

El modo manual muestra la ruta Connect, el ID de relay de la instancia y los triggers soportados (`Grab`, `Download`, `Upgrade`, incidencias y recuperación, interacción manual; Sonarr añade `Import Complete`). La prueba usa `POST notification/test` con una configuración temporal y no persiste el registro. Las credenciales se mantienen solo en el estado de pantalla y en el registro remoto de Connect; no se escriben en logs.

## Riesgos

- Las API keys pueden carecer de permisos de lectura o escritura Connect → detectar el error antes de crear; no degradar a borrado o reemplazo.
- El servidor puede devolver contratos distintos → crear a partir de `notification/schema` y dejar que la API rechace un payload inválido sin tocar otras entradas.
- El relay Basic Auth sin TLS solo es seguro en una red privada → la guía conserva la recomendación de LAN/Tailscale o proxy TLS del README de AM-10.
