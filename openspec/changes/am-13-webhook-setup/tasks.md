# Tareas

## 1. Contrato Connect compartido

- [x] 1.1 Modelar los recursos Connect/schema de forma que se preserven campos desconocidos de Radarr/Sonarr; añadir una prueba de preservación.
- [x] 1.2 Implementar detección, prueba, creación, activación/desactivación reversible y borrado en los clientes Radarr/Sonarr.
- [x] 1.3 Añadir pruebas de serialización y rutas HTTP para ambos clientes.

## 2. Flujo seguro de configuración

- [x] 2.1 Añadir detección por destino y evitar duplicados antes de crear.
- [x] 2.2 Registrar localmente solo los IDs que haya creado la app; verificar endpoint e identidad antes de modificar/eliminar y guardar los triggers que deben restaurarse antes de desactivar.
- [x] 2.3 Añadir pruebas de idempotencia, permisos/fallo parcial y desactivación reversible.

## 3. UI Android y guía

- [x] 3.1 Añadir guía manual por instancia Radarr/Sonarr con URL, identidad y triggers.
- [x] 3.2 Añadir prueba y configuración automatizada con consentimiento explícito.
- [x] 3.3 Añadir acciones de desactivar/reactivar restaurando los triggers previos y rollback confirmado limitado a entradas propias.
- [x] 3.4 Localizar los textos añadidos en inglés base y español.

## 4. Validar y registrar

- [x] 4.1 Ejecutar los checks del workflow Android aplicables.
- [x] 4.2 Revisar el diff y registrar resultados/limitaciones en AR-13.

## Resultados de validación

- `git diff --check`: correcto.
- `python3 scripts/validate_localization_catalogs.py`: correcto; el validador avisa de 27 definiciones duplicadas preexistentes en el catálogo base.
- Catálogos Connect: 48 claves en inglés base y 48 en español; conjuntos idénticos y sin valores vacíos.
- Con JDK 21 y Android SDK en `/tmp/arrmatey-toolchain`, `./gradlew spotlessCheck lintDebug :webhookRelay:test :shared:testAndroidHostTest :networking:testAndroidHostTest :composeApp:testDebugUnitTest :composeApp:assembleDebug --continue`: `BUILD SUCCESSFUL`; 589 tests, 0 fallos ni errores. Los 11 tests de `ConnectWebhookManagerTest` pasan, incluidos configuración repetida sin duplicados, fallo de permisos sin borrar conexiones, fallo parcial seguro y desactivación/reactivación reversible.
- CI de la PR #29, run `51428678097` sobre `3e133ded`: `Detect Changes`, `Lint, Test, and Build Android` y `Android Status Check` en verde; también pasan el smoke test privado de ntfy, su limpieza y el build/test FCM.
- El run anterior `51398756659`, sobre `b5fbe051`, falló por el tipo `Collection<String>`/`Set<String>?` y Spotless. El arreglo corrigió el tipo; la validación completa descubrió y corrigió además el import de extensiones Moko y un smart cast nullable entre módulos.
- La CLI OpenSpec no está instalada en este entorno; el cambio se redactó con la estructura `spec-driven` del repositorio, pero no se pudo validar con la CLI.
- Los criterios de aceptación quedan demostrados por las pruebas de manager aprobadas y el workflow verde. Las rutas HTTP de ambos clientes también se incluyen en la suite compartida.
- Decisiones y evidencia inicial: comentario 10016 de AR-13. Corrección y resultado local: comentario 10018. AR-13 permanece «En curso» mientras la PR #29 siga abierta; no se ha marcado como completada.
