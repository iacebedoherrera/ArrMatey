# Spec Delta

## ADDED Requirements

### Requirement: Sobre estable para el receptor Android
El publicador ntfy SHALL exponer mediante el campo `click` una URI ArrMatey con `eventId`, fuente, ID de instancia remota y tipo normalizado. SHALL mantener el texto del aviso como título multimedia o texto genérico y no SHALL añadir credenciales ni contenido JSON de diagnóstico.

#### Scenario: Evento publicable
- **WHEN** el relay publica un evento normalizado
- **THEN** el mensaje ntfy conserva `eventId`, fuente, instancia y tipo en metadatos legibles por API, y el cuerpo visible solo contiene el título multimedia o el texto genérico

#### Scenario: Repetición del relay
- **WHEN** el relay vuelve a publicar el mismo evento tras una respuesta perdida
- **THEN** el nuevo mensaje ntfy expone el mismo `eventId` y la misma identidad remota aunque ntfy asigne un ID de mensaje distinto
