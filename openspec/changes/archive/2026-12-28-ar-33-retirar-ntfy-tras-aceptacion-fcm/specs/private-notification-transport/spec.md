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

La operación SHALL documentar salud de webhookRelay, webhooks Radarr/Sonarr y FCM, y SHALL preservar el outbox, el registro FCM y secretos de otros servicios durante una actualización de rollback. Los checks tras la retirada SHALL validar los endpoints conservados sin exigir ntfy; la limpieza SHALL eliminar solo recursos ntfy obsoletos.

#### Scenario: Servicio saludable

- **WHEN** se comprueba la pila tras retirar ntfy
- **THEN** webhookRelay, webhooks Radarr/Sonarr y rutas FCM informan salud sin requerir un endpoint ntfy

#### Scenario: Rollback de la aplicación

- **WHEN** una regresión requiere revertir el comportamiento de la aplicación
- **THEN** el operador aplica una actualización correctiva de ArrMatey y conserva el outbox, el registro FCM y sus secretos
