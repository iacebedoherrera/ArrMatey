# Proposal

## Why

La sincronización de `upstream` está definida manualmente, pero todavía no hay una revisión diaria que mantenga `main` como espejo ni que abra una integración revisable hacia `custom`. Automatizarla con límites seguros permitirá detectar conflictos y fallos con evidencia, mientras `custom` conserva el último release estable.

## What Changes

- Programar una comprobación diaria de `upstream/main`, con ejecución manual de recuperación.
- Actualizar `main` solo mediante avance rápido; preparar o actualizar una rama `sync/*` y una PR hacia `custom`, sin integrar cambios automáticamente ni forzar actualizaciones de `custom`.
- Registrar conflictos y fallos de CI o de la automatización en una incidencia trazable, sin publicar releases ni APK.
- Habilitar CI para PR hacia `custom` en los workflows Android e iOS.
- Tras instalar el workflow en `custom`, cambiar la rama predeterminada del repositorio a `custom`, como ha elegido el usuario, para que GitHub ejecute allí el evento programado.
- Registrar en la ficha AM-04 la decisión, las evidencias del ensayo y el resultado de CI al completar la implementación.

## Capabilities

### New Capabilities

No aplica. Es automatización de repositorio y CI; no añade comportamiento funcional a ArrMatey. El cambio ya declara `skip_specs: true`.

### Modified Capabilities

No aplica. No hay especificaciones existentes y no se modifica un requisito funcional.

## Impact

- GitHub Actions: workflows de Android e iOS y un workflow diario de sincronización.
- Ramas `upstream/main`, `main`, `sync/*` y `custom`; la configuración de GitHub cambiará su rama predeterminada de `main` a `custom`.
- Una GitHub App instalada en el repositorio, con secretos de instalación y permisos mínimos, para publicar actualizaciones y PR que activen CI sin aprobación manual.
- Incidencias de GitHub para fallos trazables. La automatización no publicará APK ni releases; la validación seguirá el flujo de CI existente.
- La ficha de Notion AM-04 recibirá la decisión y las evidencias una vez ejecutada y validada la implementación.
