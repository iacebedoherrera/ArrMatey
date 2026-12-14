# Proposal

## Why

El repositorio ya tiene OpenSpec, workflows de Android y una plantilla de PR, pero el workflow Android solo escucha `main` y `master`. Las PR del fork se dirigen a `custom`, por lo que la CI existente no valida su flujo habitual; además, las instrucciones de PR aún reflejan las ramas del proyecto upstream.

## What Changes

- Ampliar el workflow Android existente para validar pushes a `custom` y PR dirigidas a `custom`, conservando los disparadores actuales y sus filtros por rutas.
- Publicar instrucciones de agente en la raíz con las convenciones del fork, el uso de OpenSpec y los criterios/comandos de validación que ya aplica Android CI.
- Alinear la plantilla de PR con el destino `custom` del fork y pedir enlace a la especificación OpenSpec en cambios no triviales.
- Registrar en la ficha AM-03 la decisión de alcance y la evidencia de CI, incluida la ejecución de checks en una PR de validación.

## Capabilities

### New Capabilities

- `android-ci`: validación automatizada de cambios Android en las ramas y PR del fork.

### Modified Capabilities

Ninguna.

## Impact

Se actualizarán `.github/workflows/android.yml` y `.github/PULL_REQUEST_TEMPLATE/pull_request_template.md`, y se añadirá `AGENTS.md`. La CI reutilizará las tareas Gradle y los permisos mínimos existentes, sin credenciales de firma ni cambios en el comportamiento de la aplicación. La ficha AM-03 de Notion recibirá las decisiones y evidencias requeridas por el backlog.
