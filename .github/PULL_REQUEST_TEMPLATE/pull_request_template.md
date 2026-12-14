## Descripción

<!--
Describe brevemente los cambios de esta PR, el problema que resuelven y, si aplica, la funcionalidad que añaden.
-->

-

## Rama de destino y OpenSpec

<!--
Las PR propias del fork normalmente salen de `feature/<slug>` creada desde `custom` y apuntan a `custom`.
Incluye un enlace a `proposal.md` o a la carpeta del cambio OpenSpec. Para cambios triviales, indica por qué no aplica.
Las contribuciones al proyecto oficial deben seguir CONTRIBUTING.md.
-->

- **Rama de origen:** `feature/<slug>`
- **Rama de destino:** `custom`
- **Cambio OpenSpec:** pega un enlace a `proposal.md` o a la carpeta del cambio (si no aplica por ser trivial, explícalo).

Para contribuir al repositorio oficial, consulta [`CONTRIBUTING.md`](../../CONTRIBUTING.md) y usa sus ramas de destino.

## Incidencia relacionada

<!--
Asocia los cambios no triviales a una incidencia aprobada cuando corresponda.
-->

Closes #___


## Tipo de cambio

<!--
Marca las opciones aplicables con `[x]`.
-->

- [ ] feat: funcionalidad nueva
- [ ] fix: corrección de error
- [ ] docs: solo documentación
- [ ] style: formato sin cambios de lógica
- [ ] refactor: refactorización
- [ ] test: pruebas
- [ ] chore: mantenimiento, herramientas o CI
- [ ] Otro: __________________


## Alcance

<!--
Resume el tamaño y las áreas afectadas.
-->

- [ ] Cambio propio del fork: destino `custom`
- [ ] Sincronización upstream: destino `custom`, según `README.md`
- [ ] Contribución al proyecto oficial: sigue [`CONTRIBUTING.md`](../../CONTRIBUTING.md)


## Plataformas y módulos afectados

<!--
Indica qué partes del proyecto cambian.
-->

- [ ] Interfaz Android
- [ ] Interfaz iOS
- [ ] Lógica Android
- [ ] Lógica iOS
- [ ] Módulos KMP compartidos (`shared` / `networking`)
- [ ] Modelos de API
- [ ] Herramientas, CI o scripts
- [ ] Documentación


## Cambios de interfaz

<!--
Si esta PR cambia la interfaz, incluye detalles y capturas. Implementa ambas plataformas cuando corresponda.
-->

- [ ] Sin cambios de interfaz
- [ ] Interfaz Android actualizada
- [ ] Interfaz iOS actualizada

**Capturas o grabaciones (si aplica)**

| Plataforma | Antes | Después |
|----------|--------|-------|
| Android  |        |       |
| iOS      |        |       |


## Notas de implementación

<!--
Explica las decisiones y los detalles de implementación relevantes.
-->

-


## Cambios incompatibles

<!--
Indica si cambia el comportamiento, las API o los datos existentes y describe la migración si hace falta.
-->

- [ ] Sin cambios incompatibles
- [ ] Sí (explica abajo)

**Detalles:**

-


## Validación

<!--
Describe las pruebas y comprobaciones realizadas.
-->

Para cambios cubiertos por Android CI, confirma el estado `Android Status Check`:

- [ ] `Android Status Check` aparece y termina correctamente.
- [ ] Para cambios en Android, código compartido o configuración de build, el check `Lint, Test, and Build Android` completa las comprobaciones aplicables: `spotlessCheck`, `lintDebug`, pruebas y build Debug.
- [ ] Si los archivos quedan fuera de los filtros Android, el build puede omitirse y el estado final indica que la omisión fue intencional.

Comando completo para cambios compartidos o de configuración Gradle:

```bash
./gradlew spotlessCheck lintDebug :shared:testAndroidHostTest :networking:testAndroidHostTest :composeApp:testDebugUnitTest :composeApp:assembleDebug --continue
```

**Pruebas manuales:**

- [ ] Verificado en Android
- [ ] Verificado en iOS

Pasos:

1.
2.
3.


## Lista de revisión

<!--
Confirma lo siguiente antes de solicitar revisión.
-->

- [ ] Incidencia vinculada si el cambio no es trivial
- [ ] Rama de destino correcta (`custom` para cambios del fork; `CONTRIBUTING.md` para upstream)
- [ ] Código conforme a las convenciones Kotlin/Swift
- [ ] Cambios visibles para usuarios documentados
- [ ] README u otra documentación actualizados si hace falta
- [ ] Sin cambios ajenos al alcance
- [ ] Sin secretos de firma de releases en CI


## Notas para revisión

<!--
Incluye preguntas abiertas, seguimientos o limitaciones conocidas.
-->

-
