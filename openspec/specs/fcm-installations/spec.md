# fcm-installations Specification

## Purpose

Permite que un relay privado entregue avisos FCM a instalaciones Android autorizadas, asociando cada destino a su propietario y protegiendo los tokens y credenciales durante todo su ciclo de vida.

## Requirements

### Requirement: Alta autenticada de una instalación
El relay SHALL aceptar altas nuevas solo con la clave de inscripción del propietario y SHALL guardar el hash de una credencial de gestión individual aportada por Android.

#### Scenario: Alta autorizada
- **WHEN** una solicitud presenta la clave del propietario, un ID aleatorio nuevo, una credencial de gestión y un token FCM
- **THEN** el relay crea la instalación y confirma el alta sin devolver ni registrar el token o la credencial

#### Scenario: Alta no autorizada
- **WHEN** una solicitud carece de clave, presenta una clave incorrecta o intenta reutilizar un ID existente con otra credencial de gestión
- **THEN** el relay rechaza la solicitud sin crear ni modificar destinos

### Requirement: El alta inicial puede reintentarse sin duplicar destinos
Android SHALL conservar el mismo ID aleatorio y la misma credencial individual mientras un alta no haya sido confirmada.

#### Scenario: Respuesta de alta perdida
- **WHEN** el relay guarda un alta pero Android pierde la respuesta y reintenta con el mismo ID y credencial
- **THEN** el relay actualiza de forma idempotente ese único destino y no crea otra instalación

### Requirement: La credencial de gestión queda limitada a su instalación
El relay SHALL autenticar la renovación y revocación con la credencial individual emitida al crear esa instalación.

#### Scenario: Gestión de la instalación propia
- **WHEN** una solicitud presenta la credencial individual vigente para su instalación
- **THEN** el relay permite renovar o revocar esa instalación

#### Scenario: Credencial de otra instalación
- **WHEN** una solicitud usa una credencial incorrecta, revocada o emitida para otra instalación
- **THEN** el relay no cambia ningún destino

### Requirement: La rotación sustituye el destino anterior
El relay SHALL reemplazar atómicamente el token activo al recibir un token nuevo de la instalación autenticada.

#### Scenario: Token rotado
- **WHEN** una instalación autenticada renueva un token FCM
- **THEN** solo el token nuevo permanece disponible para entregas futuras

### Requirement: La revocación retira el destino
El relay SHALL retirar el token de una instalación revocada de todos los destinos activos.

#### Scenario: Instalación retirada
- **WHEN** la aplicación revoca una instalación con su credencial de gestión
- **THEN** las entregas futuras dejan de incluir su token y la operación no afecta a otras instalaciones

#### Scenario: Retirada antes de confirmar el alta
- **WHEN** Android retira una instalación cuyo alta aún no llegó al relay
- **THEN** la revocación idempotente termina sin crear ni dejar un destino activo

### Requirement: Los tokens quedan protegidos en tránsito y almacenamiento
El relay SHALL exigir transporte TLS fuera de loopback y SHALL cifrar los tokens persistidos con una clave configurada fuera de SQLite.

#### Scenario: Persistencia de un token
- **WHEN** una alta o rotación se guarda correctamente
- **THEN** SQLite no contiene el token en texto claro y la clave de cifrado no se guarda en la base de datos

#### Scenario: Respuesta o error del relay
- **WHEN** el relay responde a una solicitud de gestión o registra un error
- **THEN** no devuelve ni escribe tokens FCM o credenciales de gestión

### Requirement: La app registra el token actual y sus cambios
Cuando hay configuración válida de inscripción, Android SHALL intentar registrar el token FCM actual al abrir la aplicación y cada vez que Firebase notifica su rotación.

#### Scenario: Token inicial o rotado
- **WHEN** Firebase proporciona el token actual a la aplicación
- **THEN** ArrMatey registra o renueva solo su instalación usando TLS y no escribe el token en logs ni telemetría

### Requirement: Los fallos de red no bloquean la recuperación
Android SHALL reintentar el registro después de fallos transitorios sin incluir el token FCM en los datos persistidos del trabajo.

#### Scenario: Registro sin conectividad
- **WHEN** el relay no está disponible durante un intento de registro
- **THEN** WorkManager reintenta cuando la red está disponible y Firebase sigue gestionando la recepción de avisos

### Requirement: El propietario puede retirar una instalación desde la app
ArrMatey SHALL permitir desconectar la instalación configurada y SHALL borrar sus credenciales locales solo después de confirmar la revocación remota.

#### Scenario: Desconexión confirmada
- **WHEN** el relay confirma la revocación solicitada desde los ajustes
- **THEN** ArrMatey borra las credenciales locales y deja de renovar esa instalación

#### Scenario: Desconexión sin red
- **WHEN** no se puede contactar con el relay al solicitar la desconexión
- **THEN** ArrMatey conserva la credencial protegida y reintenta la revocación sin volver a registrar el destino

### Requirement: La exposición manual del token queda limitada al diagnóstico
La pantalla Developer settings SHALL conservar la consulta y copia manual del token solo como herramienta de diagnóstico y SHALL explicar que el registro normal es automático.

#### Scenario: Diagnóstico manual
- **WHEN** una persona consulta el token desde Developer settings
- **THEN** la app muestra el token solo en esa pantalla y no lo guarda, copia automáticamente ni lo envía por esa acción
