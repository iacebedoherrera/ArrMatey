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

- [ ] 4.1 Ejecutar los checks del workflow Android aplicables.
- [x] 4.2 Revisar el diff y registrar resultados/limitaciones en AR-13; los criterios de aceptación siguen pendientes de demostración por CI.

## Resultados de validación

- `git diff --check`: correcto.
- `python3 scripts/validate_localization_catalogs.py`: correcto; el validador avisa de 27 definiciones duplicadas preexistentes en el catálogo base.
- Catálogos Connect: 48 claves en inglés base y 48 en español; conjuntos idénticos y sin valores vacíos.
- `./gradlew :shared:testAndroidHostTest :composeApp:compileDebugKotlinAndroid`: no ejecutado; Gradle termina antes de configurar porque `JAVA_HOME` no está definido y no hay `java` en `PATH`.
- La CLI OpenSpec no está instalada en este entorno; el cambio se redactó con la estructura `spec-driven` del repositorio, pero no se pudo validar con la CLI.
- Las pruebas de manager y rutas HTTP están añadidas, pero no se consideran demostradas hasta que puedan ejecutarse en un entorno con JDK 21 y Android SDK.
- La decisión técnica, el commit y la PR se registraron en el comentario 10016 de AR-13; el issue sigue «En curso» y la validación de CI está pendiente.
