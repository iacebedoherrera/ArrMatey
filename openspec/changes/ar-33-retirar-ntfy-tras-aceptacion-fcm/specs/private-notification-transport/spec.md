# Spec Delta

## Purpose

Retirar los requisitos del servicio ntfy cuando FCM haya superado la puerta de aceptación definida en notification-transport-retirement.

## REMOVED Requirements

### Requirement: Acceso privado con TLS

### Requirement: ACL por usuario y tópico

### Requirement: Entrega del evento de prueba

### Requirement: Retención acotada

### Requirement: Sobre estable para el receptor Android

## MODIFIED Requirements

### Requirement: Salud y rollback documentados

Antes de deshabilitar el servicio privado ntfy, la operación SHALL documentar la salud de webhookRelay, webhooks Radarr/Sonarr y FCM, los pasos de rollback de app y despliegue, las versiones instaladas que aún dependen del servicio y la conservación de datos/secretos durante la ventana acordada. Tras cerrarla, los checks SHALL validar el relay y sus endpoints conservados sin exigir ntfy. El procedimiento SHALL eliminar solo volúmenes y credenciales ntfy obsoletos y SHALL preservar el outbox, el registro FCM y secretos de otros servicios.

#### Scenario: Rollback antes del cierre de la ventana

- **WHEN** se necesita revertir el despliegue durante la ventana documentada
- **THEN** el operador puede restaurar la aplicación, la configuración anterior y el servicio ntfy sin depender de datos ya borrados

#### Scenario: Health check después de la retirada

- **WHEN** se comprueba la pila tras finalizar la retirada
- **THEN** webhookRelay, las rutas de Radarr/Sonarr y las rutas FCM informan salud sin requerir un endpoint ntfy
