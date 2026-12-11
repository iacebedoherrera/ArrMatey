# Tasks

## 1. CI de la rama estable

- [ ] 1.1 Añadir `custom` a los filtros `push` y `pull_request` de los workflows Android e iOS, conservando los filtros por rutas y los checks de estado; verificar en una PR hacia `custom` que ambos workflows se ejecutan y que sus checks reflejan correctamente los cambios incluidos.

## 2. Espejo y PR de sincronización

- [ ] 2.1 Implementar el workflow diario y manual con modo de simulación; actualizar `main` y `sync/upstream-main` solo mediante fast-forward, sin escribir en `custom`; verificar con repositorios Git temporales que el avance upstream mueve `main`, que una divergencia detiene el espejo sin cambiar `main` y que un conflicto hacia `custom` deja `custom` intacta aunque `main` avance, sin ejecutar force-push.
- [ ] 2.2 Crear o actualizar una única PR desde `sync/upstream-main` hacia `custom` con token de GitHub App de alcance mínimo; verificar que dos ejecuciones consecutivas no duplican ramas o PR y que los eventos de la PR inician CI sin aprobación manual.
- [ ] 2.3 Documentar en README la configuración del scheduler, la GitHub App, el cambio de rama predeterminada, el modo de recuperación y los límites de seguridad; verificar que las instrucciones coinciden con los workflows y el flujo de ramas existente.

## 3. Reporte de fallos

- [ ] 3.1 Añadir el reporte idempotente de fallos de sincronización como una incidencia identificable; verificar con fallos controlados que la segunda ejecución actualiza la misma incidencia e incluye fase, SHA upstream y URL del workflow.
- [ ] 3.2 Añadir un workflow de reporte para fallos de Android CI e iOS CI en la rama de sincronización, con permisos `actions: read` e `issues: write`, sin descargar ni ejecutar código de la PR; verificar que una ejecución fallida actualiza esa incidencia con PR y enlace a la ejecución y que no publica un GitHub Release ni un APK firmado.

## 4. Despliegue y aceptación

- [ ] 4.1 Configurar la GitHub App en el repositorio y guardar sus secretos; verificar que los tokens de sincronización solo tienen `contents: write` y `pull-requests: write`, y que el job de incidencias usa permisos separados.
- [ ] 4.2 Después de integrar y revisar los workflows en `custom`, cambiar la rama predeterminada del repositorio a `custom`; verificar el valor con la API de GitHub, ejecutar el workflow manual en modo de simulación y confirmar que su referencia es `custom` y que el cron diario está activo allí.
- [ ] 4.3 Ejecutar el ensayo de aceptación con una actualización upstream y un conflicto simulado; comprobar la PR y CI, que el fallo crea o actualiza una sola incidencia, que `custom` conserva su SHA hasta la revisión humana y que no se publica ningún APK; registrar decisión, SHA, PR, ejecuciones, incidencia y resultados en la ficha Notion AM-04.
