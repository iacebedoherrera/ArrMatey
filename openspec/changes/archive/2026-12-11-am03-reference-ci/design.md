# Design

## Context

El workflow `.github/workflows/android.yml` ya ejecuta `spotlessCheck`, `lintDebug`, las pruebas Android host/unitarias y `assembleDebug`, con filtros por rutas. Sus eventos `push` y `pull_request` solo incluyen `main` y `master`, aunque el README del fork define `custom` como rama estable y `feature/<slug>` como origen de PR hacia `custom`. El workflow usa permisos mínimos, fija las acciones por SHA y desactiva la persistencia de credenciales de checkout.

El repositorio ya tiene OpenSpec con el esquema `spec-driven` y artefactos archivados para AM-01 y AM-02. También existe una plantilla de PR, pero describe `master` y ramas de funcionalidad del upstream. No se encontró un `AGENTS.md` del proyecto. Se conserva `CONTRIBUTING.md` para las contribuciones al upstream.

## Goals / Non-Goals

**Goals:**

- Hacer que la CI Android existente cubra el flujo de PR y pushes de `custom`.
- Mantener estados comprensibles cuando los filtros por rutas omitan el build.
- Hacer accesibles las convenciones del fork, OpenSpec y aceptación de CI desde las instrucciones de agente y la plantilla de PR.

**Non-Goals:**

- Cambiar las tareas Gradle, añadir dependencias o modificar código de la aplicación.
- Cambiar los eventos o checks de iOS, crear automatización de sincronización upstream, configurar protección de ramas o publicar APKs firmados.
- Modificar las reglas de contribución del repositorio upstream.

## Decisions

1. **Extender el workflow existente.** Añadir `custom` a los filtros de ramas de `push` y `pull_request`, conservando `main`, `master` y `workflow_dispatch`. Esto evita duplicar tareas y mantiene una única definición para lint, pruebas y build.

2. **Conservar los filtros por rutas y el estado final.** Mantener la selección actual de cambios en `composeApp`, `shared`, `networking` y configuración de build. El job de estado final debe distinguir un fallo de un build omitido intencionalmente, para que una PR documental no aparezca como una validación Android fallida ni quede sin estado visible.

3. **Mantener el modelo de seguridad de CI.** Los checks seguirán limitados a `contents: read`, con `persist-credentials: false` y acciones fijadas por SHA. El build Debug no usará los secretos de firma de releases ni necesitará permisos de escritura.

4. **Separar el flujo del fork del flujo upstream.** Añadir `AGENTS.md` en la raíz con arquitectura relevante, flujo `custom`/`feature/*`, uso de OpenSpec y validaciones Android existentes. Ajustar la plantilla para que una PR del fork tenga como destino predeterminado `custom` y enlace a su cambio OpenSpec; las contribuciones al upstream seguirán `CONTRIBUTING.md`.

5. **Verificar con una PR dirigida a `custom`.** Tras disponer de los disparadores en la rama base, comprobar que una PR con una ruta cubierta presenta los checks Android y su estado final. Registrar en AM-03 el commit probado, la ejecución y cualquier fallo conocido; no usar la ejecución histórica de AM-01 como sustituto de una validación actual.

## Risks / Trade-offs

- [El build no se ejecuta por una omisión en los filtros de rutas] → Revisar los filtros junto con las carpetas y archivos de configuración Gradle; confirmar en la PR de validación que se ejecuta el job correcto.
- [La plantilla del fork confunde una contribución al upstream con una PR a `custom`] → Indicar el destino normal del fork y conservar un enlace claro a las reglas upstream separadas.
- [Una acción externa necesita permisos mayores o credenciales] → Mantener las acciones fijadas por SHA y el acceso de solo lectura; documentar cualquier excepción antes de añadirla y no introducir secretos de firma en CI.

## Migration Plan

1. Actualizar los eventos del workflow Android y revisar que sus filtros cubren los módulos y la configuración que determinan las tareas existentes.
2. Añadir `AGENTS.md` y alinear la plantilla de PR con el flujo del fork y OpenSpec, manteniendo las instrucciones upstream en `CONTRIBUTING.md`.
3. Ejecutar los checks de referencia en el commit base de `custom`; registrar los fallos previos o limitaciones con su evidencia, si los hubiera.
4. Verificar los checks en una PR dirigida a `custom` con cambios cubiertos por los filtros y guardar en AM-03 el SHA y los resultados.

Si una modificación de workflow impide disparar la validación, revertir ese cambio de configuración, conservar el resultado de la rama estable y corregir los filtros antes de repetir la verificación. No se requiere migración de datos ni de la aplicación.
