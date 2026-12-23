# private-notification-transport Specification

## Purpose

Define una integración ntfy reproducible para eventos de ArrMatey que limite el acceso a la red privada, a usuarios y tópicos autorizados, con transporte TLS, almacenamiento acotado y comprobaciones operativas.

## Requirements

### Requirement: Acceso privado con TLS
El entorno de integración SHALL usar TLS en su punto de entrada y SHALL escuchar solo en loopback por defecto. SHALL documentar el uso de Tailscale Serve como entrada HTTPS privada y SHALL no configurar Funnel ni publicar una dirección pública.

#### Scenario: Arranque con valores predeterminados
- **WHEN** se inicia el entorno sin cambiar la dirección de enlace
- **THEN** los servicios solo se publican en loopback y las solicitudes de integración usan TLS en el punto de entrada

#### Scenario: Acceso por Tailscale Serve
- **WHEN** el operador configura manualmente Tailscale Serve hacia el puerto local documentado
- **THEN** los clientes del tailnet reciben el endpoint mediante HTTPS y el despliegue no activa Funnel

### Requirement: ACL por usuario y tópico
ntfy SHALL denegar el acceso por defecto. SHALL conceder al usuario de `webhookRelay` permiso de escritura solo en el tópico configurado y al usuario destinatario permiso de lectura solo en su tópico.

#### Scenario: Publicación y lectura autorizadas
- **WHEN** `webhookRelay` publica con su token en el tópico de un usuario y ese usuario se suscribe con sus credenciales
- **THEN** el servidor acepta la publicación y entrega el evento al usuario autorizado

#### Scenario: Acceso no autorizado
- **WHEN** un cliente anónimo, un usuario incorrecto o un usuario que no tiene permiso intenta publicar o leer el tópico
- **THEN** ntfy rechaza la solicitud y no expone el mensaje

### Requirement: Entrega del evento de prueba
El despliegue SHALL incluir un recorrido de prueba que envíe un evento de Radarr o Sonarr al receptor, compruebe su autenticación y confirme su publicación en el tópico configurado.

#### Scenario: Evento autenticado recibido
- **WHEN** una instancia de prueba envía un payload admitido con Basic Auth válido
- **THEN** el receptor acepta el evento y el destinatario autorizado puede leerlo desde ntfy

#### Scenario: Webhook sin autenticación válida
- **WHEN** el webhook llega sin credenciales o con credenciales incorrectas
- **THEN** el receptor responde `401` y no crea ni publica el evento

### Requirement: Retención acotada
ntfy SHALL guardar los mensajes en caché persistente durante un máximo de 72 horas por defecto. El relay SHALL conservar eventos entregados durante 30 días por defecto y SHALL mantener pendientes o fallidos hasta que se entreguen o se resuelvan manualmente.

#### Scenario: Evento entregado fuera de retención
- **WHEN** un evento entregado supera la retención del relay
- **THEN** el relay lo elimina de SQLite sin eliminar eventos pendientes o fallidos

#### Scenario: Mensaje ntfy expirado
- **WHEN** un mensaje supera la duración configurada de caché
- **THEN** ntfy deja de ofrecerlo a una nueva suscripción

### Requirement: Salud y rollback documentados
El despliegue SHALL comprobar la salud del receptor y de ntfy, y SHALL documentar cómo validar la salud y detener o revertir la versión sin borrar los volúmenes persistentes.

#### Scenario: Servicio saludable
- **WHEN** el endpoint de salud del receptor y la comprobación de ntfy responden satisfactoriamente
- **THEN** el entorno informa ambos servicios como saludables

#### Scenario: Rollback de la aplicación
- **WHEN** una nueva imagen del relay debe revertirse
- **THEN** el operador puede detener la pila y volver a la imagen anterior conservando la base de eventos y la caché

### Requirement: Sobre estable para el receptor Android
El publicador ntfy SHALL exponer mediante el campo `click` una URI ArrMatey con `eventId`, fuente, ID de instancia remota y tipo normalizado. SHALL mantener el texto del aviso como título multimedia o texto genérico y no SHALL añadir credenciales ni contenido JSON de diagnóstico.

#### Scenario: Evento publicable
- **WHEN** el relay publica un evento normalizado
- **THEN** el mensaje ntfy conserva `eventId`, fuente, instancia y tipo en metadatos legibles por API, y el cuerpo visible solo contiene el título multimedia o el texto genérico

#### Scenario: Repetición del relay
- **WHEN** el relay vuelve a publicar el mismo evento tras una respuesta perdida
- **THEN** el nuevo mensaje ntfy expone el mismo `eventId` y la misma identidad remota aunque ntfy asigne un ID de mensaje distinto
