# Tasks

## 1. Guía del fork y plantilla de PR

- [x] 1.1 Añadir `AGENTS.md` en la raíz con las convenciones del fork, el flujo OpenSpec, los módulos relevantes y los comandos Android de CI; verificar que las rutas y comandos coinciden con `README.md`, `openspec/config.yaml` y `.github/workflows/android.yml`.
- [x] 1.2 Alinear `.github/PULL_REQUEST_TEMPLATE/pull_request_template.md` con PR de `feature/<slug>` hacia `custom`, incluir el enlace al cambio OpenSpec y los checks requeridos; verificar que las contribuciones a upstream siguen apuntando a `CONTRIBUTING.md`.

## 2. CI Android para custom

- [x] 2.1 Añadir `custom` a los eventos `push` y `pull_request` de `.github/workflows/android.yml`, conservando `main`, `master` y la ejecución manual; verificar que el diff conserva permisos de solo lectura y no añade secretos de firma.
- [x] 2.2 Revisar los filtros por rutas y el job de estado final para que cambios Android/shared ejecuten lint, pruebas y build Debug, y que una PR fuera de esos filtros muestre una omisión intencional; comprobar la sintaxis del workflow y que una edición del propio workflow activa la ruta de checks.

## 3. Validación y evidencia de AM-03

- [ ] 3.1 Ejecutar en el commit base de `custom` `./gradlew spotlessCheck lintDebug :shared:testAndroidHostTest :networking:testAndroidHostTest :composeApp:testDebugUnitTest :composeApp:assembleDebug --continue`; registrar el resultado actual o los fallos conocidos con evidencia.
- [ ] 3.2 Verificar una PR dirigida a `custom` con cambios cubiertos por los filtros; confirmar que aparecen el estado Android final y los checks esperados. Si los disparadores aún no están disponibles en la rama base, repetir la verificación con una PR posterior cuando estén activos.
- [ ] 3.3 Registrar en la ficha AM-03 el commit probado, la PR y sus checks, las decisiones y cualquier fallo conocido; volver a leer la ficha y confirmar que la evidencia quedó guardada.
