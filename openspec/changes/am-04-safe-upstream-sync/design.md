# Design

## Context

El README establece que `main` refleja `upstream/main`, que `custom` contiene la versión estable del fork y que las sincronizaciones llegan a `custom` mediante PR desde `sync/*`. No se deben forzar actualizaciones ni integrar directamente en `custom`. En este checkout, los workflows Android e iOS filtran eventos `push` y `pull_request` por `main` y `master`, aunque las instrucciones del repositorio describen `custom` como destino de CI. La rama predeterminada publicada sigue siendo `main` (comprobada el 11 de diciembre de 2026). La API de GitHub no muestra reglas de protección ni rulesets para `main` o `custom`; el flujo deberá cumplir sus límites en código, sin escribir nunca en `custom`.

GitHub ejecuta `schedule` solo desde la rama predeterminada. Además, los eventos creados con `GITHUB_TOKEN` no vuelven a iniciar workflows automáticamente; las PR creadas con ese token pueden quedar pendientes de aprobación para ejecutar CI. Véase la propuesta para el motivo y el alcance.

## Goals / Non-Goals

**Goals:**

- Mantener `main` como espejo de upstream cuando la actualización sea un avance rápido.
- Presentar cambios upstream en una sola PR revisable hacia `custom` y conservar la rama estable si hay conflictos o fallos.
- Hacer que CI de Android e iOS valide las PR dirigidas a `custom`.
- Dejar fallos de sincronización y de CI asociados a una incidencia con referencias a la ejecución, commit upstream y PR.

**Non-Goals:**

- Fusionar PR automáticamente, resolver conflictos automáticamente o escribir directamente en `custom`.
- Reescribir `main` si upstream reescribe su historial.
- Firmar, publicar o adjuntar APK a un Release desde este flujo. Los artefactos Debug temporales propios del CI existente no son publicaciones de Release.
- Cambiar reglas de protección de ramas para eludir revisiones o permisos existentes.

## Decisions

1. **Alojar el scheduler en `custom` y convertirla en la rama predeterminada.** El workflow de sincronización se incorpora primero a `custom`; después, una persona con acceso de administración cambia la rama predeterminada. Así GitHub puede ejecutar el cron diario desde la rama que contiene la versión estable y las instrucciones del fork. Se incluye `workflow_dispatch` para recuperación manual. El cron se fijará en una hora UTC que no coincida con el inicio de la hora, donde GitHub puede retrasar o descartar ejecuciones. Una agenda externa evitaría el cambio de rama, pero el usuario eligió `custom` como predeterminada.

2. **Actualizar el espejo con fast-forward y detenerse ante divergencias.** El job compara `origin/main` con el SHA obtenido de `upstream/main`. Solo envía ese SHA a `main` si el `main` actual es ancestro; nunca usa `--force`. Un rechazo del servidor, una reescritura de upstream o una carrera al actualizar la referencia detiene la ejecución y genera una incidencia. Después de avanzar `main`, comprueba la integración del SHA upstream con `custom` antes de avanzar `sync/upstream-main`. Si hay conflicto, `main` puede quedar actualizado, pero la rama de sincronización conserva su SHA anterior y no se abre ni actualiza la PR. Si la integración es limpia, prepara o avanza `sync/upstream-main` mediante fast-forward. Mantener una única PR evita duplicar el mismo conjunto de commits cada día.

3. **Mantener la integración humana.** La PR automática apunta a `custom` y queda abierta para revisión; la automatización no la aprueba ni fusiona. Los checks existentes conservan sus filtros por rutas. Se añade `custom` a los filtros de `push` y `pull_request` de Android e iOS para que el CI establecido pueda validar la integración y los cambios propios de esa rama.

4. **Usar una GitHub App para las escrituras y separar el reporte.** El job de sincronización obtiene un token de instalación breve, limitado al repositorio, con `contents: write` y `pull-requests: write`; la App necesita esos permisos y secretos de instalación configurados en GitHub. Este token permite que los eventos de la PR automática inicien CI sin una aprobación manual. El token nunca se pasa a Android o iOS CI ni se usa para ejecutar el código de la PR. Se fijan las acciones externas a SHA completo, siguiendo la convención del repositorio.

5. **Informar fallos sin dar permisos de escritura al CI.** Los errores de sincronización se manejan en un job de reporte separado. Otro workflow escucha la finalización de Android CI e iOS CI y actúa solo ante fallos de PR de `sync/upstream-main`; comprueba mediante la API el repositorio, el workflow y la PR, y solo descarga el código confiable de `custom`, nunca el código de la PR. Un token de `GITHUB_TOKEN` limitado a `actions: read`, `issues: write` y los permisos de lectura necesarios crea o actualiza una incidencia identificable, con fecha, SHA, fase, PR y URL de la ejecución. El cuerpo mantiene una sección por `run_id`: los reintentos actualizan esa sección y las ejecuciones nuevas conservan el historial en la misma incidencia. Los valores del evento se pasan como datos, no se interpolan en comandos de shell.

6. **No publicar APK desde la sincronización.** El workflow de upstream no llama a procesos de release, firma ni publicación. Los workflows de CI pueden conservar su artefacto Debug temporal cuando terminan correctamente; un fallo no crea un GitHub Release ni un APK firmado.

Referencias de comportamiento de GitHub: [eventos de Actions y `schedule`](https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows), [`GITHUB_TOKEN` y eventos derivados](https://docs.github.com/en/actions/concepts/security/github_token), [crear un token de GitHub App](https://github.com/actions/create-github-app-token) y [cambiar la rama predeterminada](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-branches-in-your-repository/changing-the-default-branch).

## Risks / Trade-offs

- [El repositorio no tiene protección de ramas configurada para `main` ni `custom`] → El workflow solo escribirá en `main` mediante fast-forward y no escribirá en `custom`; la PR y la ausencia de force-push se aplican en el flujo, no mediante una regla de GitHub.
- [Los permisos de la App pueden ser insuficientes para actualizar `main`] → Solicitar solo los permisos necesarios y crear una incidencia si el servidor rechaza el avance rápido; no conceder una excepción que permita saltarse protecciones.
- [Upstream puede reescribir `main`, lo que impide que el espejo avance sin forzar] → Detenerse, conservar las referencias actuales y pedir resolución manual documentada.
- [Un conflicto impide que GitHub ejecute `pull_request` CI] → Detectarlo antes de crear o actualizar la PR y registrar SHA y evidencia en la incidencia; probar ese camino con un conflicto simulado.
- [Upstream puede cambiar `.github/workflows`, lo que requiere permiso adicional para escribir esos archivos] → La App no recibe `workflows: write`; detenerse antes de escribir referencias. Un mantenedor revisa los cambios y, si los aprueba, adelanta `main` y `sync/upstream-main` por fast-forward con una identidad autorizada para publicar workflows; después se repite la simulación. El procedimiento está en README.
- [El cron puede retrasarse o quedar desactivado tras un periodo largo sin actividad en el repositorio público] → Elegir una hora no redonda, permitir ejecución manual y comprobar la fecha de última ejecución durante el seguimiento.
- [Cambiar la rama predeterminada afecta la página inicial y los clones nuevos del fork] → Hacerlo después de integrar y revisar los workflows en `custom`, anunciar el cambio en la documentación y conservar `main` como espejo.
- [Una configuración incompleta de la GitHub App puede impedir escrituras o el inicio de CI] → Probar primero en modo de simulación, validar permisos y credenciales sin imprimir secretos, y no activar el flujo real hasta completar la configuración.

## Migration Plan

1. Añadir a `custom` los filtros de CI y los workflows de sincronización y reporte; abrir una PR normal desde la rama de trabajo y comprobar sus checks.
2. Crear o instalar la GitHub App para este repositorio y configurar su ID y clave privada en el Environment `upstream-sync`. Confirmar que las reglas actuales permiten actualizaciones fast-forward de `main`; no cambiar reglas para omitir revisiones.
3. Cambiar la rama predeterminada de `main` a `custom` después de que los workflows estén presentes en `custom`. La operación requiere acceso de administración y la decisión ya está autorizada por el usuario.
4. Ejecutar primero una simulación manual con repositorios Git temporales. Después hacer una ejecución controlada contra el fork, comprobar el espejo, la PR, los checks Android/iOS y los reportes de error antes de dejar activo el cron diario.
5. Registrar la decisión, comandos, resultados y límites en la ficha AM-04 de Notion.

Para revertir el despliegue, deshabilitar el cron y el workflow de reporte; si fuera necesario, restaurar `main` como rama predeterminada mediante la configuración del repositorio. `custom` permanece sin cambios automáticos y `main` conserva su último SHA aceptado. No se revierten commits con force-push.

## Open Questions

- La persona administradora debe elegir la hora UTC del cron y crear/instalar la GitHub App; ambos detalles pueden fijarse al implementar sin cambiar esta arquitectura.
