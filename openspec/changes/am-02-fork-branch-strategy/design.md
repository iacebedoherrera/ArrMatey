# Design

## Context

AM-01 auditó `upstream/main` en `6d09790270fb069c1c6dac754c1804054d614a20`. En este checkout `main` coincide con ese commit y `upstream` apunta al repositorio oficial; aún no existe `origin`. La rama de trabajo actual contiene documentación y artefactos locales de AM-01 posteriores a esa base, por lo que `main` debe seguir apuntando solo a upstream. La licencia MIT está en `LICENSE.md`; el README actual enlaza a `LICENSE`, que no existe. `docs/audits/AM-01.md` documenta el flujo de compilación Android reproducible.

## Goals / Non-Goals

**Goals:**

- Separar una rama espejo de upstream de la rama estable personalizada.
- Evitar que una sincronización de upstream sobrescriba cambios de `custom`.
- Conservar la evidencia local de AM-01 y fijar una base de compilación verificable.
- Documentar el proceso de sincronización, contribuciones y licencia en el README.

**Non-Goals:**

- Automatizar la sincronización o crear nuevos workflows de CI; se evaluará aparte.
- Publicar releases, abrir PRs reales a upstream, cambiar la licencia o configurar secretos de firma.
- Cambiar código o comportamiento de la aplicación.

## Decisions

1. **Confirmar destino y visibilidad antes de crear el fork.** La cuenta propietaria, la visibilidad y los permisos se verifican antes de cualquier creación remota. Si faltan, se registra el bloqueo y no se publica el repositorio. La autenticación se hace con el gestor de credenciales o una clave SSH; las URL de remotos no contienen tokens.
2. **Mantener `main` como espejo puro.** `main` sigue la rama principal real de upstream y se actualiza sin commits personalizados ni force-push. Se conserva `upstream` para el repositorio oficial y `origin` para el fork.
3. **Separar la versión personalizada en `custom`.** `custom` nace del trabajo revisado de AM-01, cuyo ancestro es el commit auditado `6d09790270fb069c1c6dac754c1804054d614a20`; así la evidencia de auditoría se conserva sin mover el espejo `main`. Las ramas `feature/<slug>` nacen de `custom` y se integran mediante PRs pequeños hacia `custom`.
4. **Sincronizar mediante revisión.** Tras actualizar `main` desde upstream, preparar una rama de sincronización y proponer sus cambios hacia `custom` mediante PR. No mezclar upstream directamente en `custom`, no aceptar conflictos automáticamente y conservar la última versión estable si las comprobaciones fallan. Los PRs al repositorio oficial se preparan aparte y siguen su `CONTRIBUTING.md`.
5. **Usar AM-01 como referencia de build y licencia.** Verificar que `custom` compila con el flujo Android registrado en `docs/audits/AM-01.md` y mantener intacta la licencia MIT. El README del fork debe enlazar a la ruta real `LICENSE.md`.

## Risks / Trade-offs

- [El fork se crea en una cuenta o con visibilidad incorrecta] → Confirmar destino, visibilidad y permisos antes de crear el recurso remoto.
- [Una sincronización reemplaza trabajo personalizado] → Mantener `main` puro y llevar las sincronizaciones a `custom` mediante una rama y PR revisables.
- [El build de `custom` difiere de la base auditada] → Registrar el SHA exacto y el resultado del flujo Android; no presentar el build de la base como prueba del HEAD personalizado.
- [Credenciales quedan expuestas en la configuración] → Usar autenticación externa al repositorio y revisar URLs, configuración y evidencias antes de registrarlas.
- [El enlace a la licencia sigue roto] → Corregir el enlace documental a `LICENSE.md` sin alterar su contenido ni titularidad.

## Migration Plan

1. Verificar que AM-01 está completada, fijar los SHA de `upstream/main` y de la rama local de AM-01, y confirmar destino, visibilidad y acceso.
2. Crear el fork; configurar `origin` y conservar `upstream`; verificar ambas conexiones sin registrar secretos.
3. Comprobar que `main` apunta a la rama principal upstream y establecer `custom` desde el trabajo de AM-01 revisado. Crear las ramas de sincronización y contribución solo mediante el flujo documentado.
4. Ejecutar en `custom` los checks Android de referencia de AM-01; documentar SHA, resultado y limitaciones.
5. Actualizar el README, revisar que la licencia MIT permanece intacta y registrar decisiones y evidencias en la ficha AM-02 de Notion.

Si falla la compilación, no avanzar la nueva base estable: conservar las referencias anteriores, documentar el fallo y resolverlo antes de considerar AM-02 completa. No eliminar el fork ni reescribir ramas remotas como mecanismo de rollback.
