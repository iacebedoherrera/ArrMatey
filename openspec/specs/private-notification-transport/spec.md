# private-notification-transport Specification

## Purpose

Define una integración ntfy reproducible para eventos de ArrMatey que limite el acceso a la red privada, a usuarios y tópicos autorizados, con transporte TLS, almacenamiento acotado y comprobaciones operativas.

## Requirements

### Requirement: Salud y rollback documentados

La operación SHALL documentar salud de webhookRelay, webhooks Radarr/Sonarr y FCM, y SHALL preservar el outbox, el registro FCM y secretos de otros servicios durante una actualización de rollback. Los checks tras la retirada SHALL validar los endpoints conservados sin exigir ntfy; la limpieza SHALL eliminar solo recursos ntfy obsoletos.

#### Scenario: Servicio saludable

- **WHEN** se comprueba la pila tras retirar ntfy
- **THEN** webhookRelay, webhooks Radarr/Sonarr y rutas FCM informan salud sin requerir un endpoint ntfy

#### Scenario: Rollback de la aplicación

- **WHEN** una regresión requiere revertir el comportamiento de la aplicación
- **THEN** el operador aplica una actualización correctiva de ArrMatey y conserva el outbox, el registro FCM y sus secretos
