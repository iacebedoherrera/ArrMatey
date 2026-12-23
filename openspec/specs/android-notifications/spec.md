# android-notifications Specification

## Purpose

Permite configurar y recibir en Android avisos de eventos multimedia por instancia, respetando los permisos del sistema, el idioma de la aplicación y las restricciones de entrega en segundo plano.

## Requirements

### Requirement: Preferencias por instancia y categoría de evento
La aplicación SHALL permitir activar o desactivar las categorías Grab, Descarga completada, Import, Mejora y Error para cada instancia. Un evento SHALL generar un aviso solo si la instancia y su categoría están activadas.

#### Scenario: Categoría desactivada
- **WHEN** llega un evento de una categoría desactivada para una instancia
- **THEN** la aplicación no publica ninguna notificación para ese evento

#### Scenario: Preferencias aisladas por instancia
- **WHEN** la misma categoría está activada en una instancia y desactivada en otra
- **THEN** solo los eventos de la instancia activada pueden generar avisos

#### Scenario: Importación de preferencias antiguas
- **WHEN** se abre una base de datos o copia de seguridad creada antes de las preferencias por evento
- **THEN** la aplicación conserva el interruptor global y asigna las categorías nuevas sin desactivar avisos previamente permitidos

### Requirement: Gestión del permiso de notificaciones
La aplicación SHALL consultar el permiso de Android antes de publicar avisos. Si el usuario lo deniega, SHALL conservar la configuración, explicar por qué no aparecen avisos y ofrecer un acceso a los ajustes de notificaciones de la aplicación.

#### Scenario: Permiso concedido
- **WHEN** llega un evento habilitado y Android permite notificaciones
- **THEN** la aplicación puede publicar el aviso en el canal correspondiente

#### Scenario: Permiso denegado
- **WHEN** el usuario activa notificaciones pero Android deniega el permiso
- **THEN** la aplicación no publica avisos y muestra una explicación con acceso a los ajustes del sistema

### Requirement: Presentación localizada por instancia y evento
La aplicación SHALL crear canales Android estables por instancia y categoría, y SHALL mostrar el tipo de evento y el nombre multimedia disponible en el idioma seleccionado. Los errores SHALL evitar incluir texto libre potencialmente sensible.

#### Scenario: Grab, Import y Error en español
- **WHEN** la interfaz usa español de España y llega un evento Grab, Import o Error habilitado
- **THEN** título, cuerpo y canal se muestran en español y describen correctamente la etapa del evento

#### Scenario: Nombre multimedia ausente
- **WHEN** un evento habilitado no contiene un nombre multimedia utilizable
- **THEN** el aviso usa un texto localizado genérico sin fallar ni mostrar valores internos del transporte

### Requirement: Recepción validada de eventos remotos
El receptor SHALL aceptar solo mensajes del ntfy configurado mediante TLS (salvo loopback) y credenciales de solo lectura. El sobre SHALL contener un identificador de evento estable, fuente, ID de instancia remota y tipo admitido. SHALL ignorar eventos inválidos, desconocidos o dirigidos a una instancia no configurada. La credencial SHALL guardarse cifrada mediante Android Keystore.

#### Scenario: Configuración del tópico privado
- **WHEN** la persona guarda URL, tópico y token de lectura válidos
- **THEN** ArrMatey inicia una sincronización y programa sondeos de ntfy con el intervalo periódico mínimo permitido por WorkManager

#### Scenario: Evento válido
- **WHEN** el transporte entrega un evento válido para una instancia configurada
- **THEN** la aplicación lo clasifica y aplica las preferencias antes de intentar publicar un aviso

#### Scenario: Evento inválido o no reconocido
- **WHEN** la carga no contiene los campos requeridos o declara un tipo no admitido
- **THEN** la aplicación no publica una notificación y no expone la carga ni credenciales en registros visibles

#### Scenario: ID de instancia remoto
- **WHEN** un mensaje de ntfy incluye un ID remoto asociado a una instancia ArrMatey
- **THEN** la aplicación aplica solo las preferencias de esa instancia y su fuente correspondiente

### Requirement: Reconexión sin avisos duplicados
La aplicación SHALL identificar de forma duradera cada evento por fuente, instancia remota e identificador estable del relay, para que un reenvío tras reconectar no produzca un segundo aviso visible. SHALL consultar los mensajes ntfy retenidos desde el cursor duradero anterior y SHALL evitar sondeos más frecuentes que los 15 minutos mínimos de WorkManager.

#### Scenario: Evento reenviado al reconectar
- **WHEN** el transporte vuelve a entregar un evento ya procesado después de una desconexión
- **THEN** la aplicación no vuelve a alertar por ese evento

#### Scenario: Evento pendiente recibido tras reconectar
- **WHEN** un evento nuevo y aún vigente llega después de recuperar la conexión
- **THEN** la aplicación lo procesa una sola vez de acuerdo con sus preferencias actuales

#### Scenario: Detención forzada y reanudación
- **WHEN** la persona vuelve a abrir ArrMatey tras forzar su detención
- **THEN** la aplicación vuelve a programar la sincronización y procesa los mensajes ntfy aún retenidos sin duplicar los ya procesados

### Requirement: Límites de entrega Android
La aplicación SHALL explicar que Doze, el ahorro de batería, la conectividad y la detención forzada pueden retrasar o impedir avisos. SHALL indicar que Android no permite a la aplicación reanudarse por su cuenta tras una detención forzada; la persona debe abrirla de nuevo.

#### Scenario: Aplicación detenida forzosamente
- **WHEN** Android mantiene la aplicación en estado de detención forzada
- **THEN** la aplicación informa de que no recibirá avisos hasta que la persona vuelva a abrirla

#### Scenario: Ahorro de batería o red no disponible
- **WHEN** Android o la red retrasan una entrega en segundo plano
- **THEN** la aplicación no afirma que la entrega sea inmediata y muestra la limitación en su ayuda de notificaciones
