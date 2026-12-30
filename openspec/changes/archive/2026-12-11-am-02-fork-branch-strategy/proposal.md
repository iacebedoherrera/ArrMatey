# Proposal

## Why

AM-01 dejó auditado y compilable el commit `6d09790270fb069c1c6dac754c1804054d614a20` de `upstream/main`, pero el checkout aún no tiene un fork remoto ni `origin`. AM-02 debe establecer una base verificable y una separación clara entre el espejo oficial y la línea personalizada para conservar la licencia y facilitar la sincronización y las contribuciones.

## What Changes

- Confirmar la cuenta de destino, la visibilidad y los permisos antes de crear el fork remoto.
- Crear el fork del repositorio oficial y configurar `origin` para el fork y `upstream` para el repositorio oficial; verificar los permisos de lectura y escritura sin incluir credenciales en las URL.
- Mantener `main` como espejo de la rama principal real de upstream y `custom` como rama estable de ArrMatey personalizado. Definir ramas de trabajo pequeñas que nazcan de `custom` y un flujo revisable para proponer sincronizaciones de `main` hacia `custom`.
- Fijar el commit auditado de AM-01 como base verificable. Comprobar que `custom` compila con el flujo Android de referencia documentado en `docs/audits/AM-01.md`.
- Documentar en el README del fork las ramas, la sincronización, las reglas de PR y la conservación de la licencia MIT existente en `LICENSE.md`.
- Registrar en la ficha AM-02 de Notion las decisiones tomadas y evidencias de remotos, ramas y compilación.

## Capabilities

### New Capabilities

Ninguna. El cambio establece el flujo de trabajo del repositorio y no introduce comportamiento de la aplicación.

### Modified Capabilities

Ninguna.

## Impact

Cambios de configuración Git y documentación del repositorio; creación de un fork remoto únicamente tras confirmar destino, visibilidad y permisos. Se valida la compilación Android existente. No se modifican APIs ni comportamiento Android/iOS, y no se cambia la licencia.
