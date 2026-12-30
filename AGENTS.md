# Instrucciones del repositorio

## Ramas del fork

- `main` refleja `main` del repositorio oficial `owenlejeune/ArrMatey`; se actualiza desde `upstream` y no recibe cambios exclusivos del fork.
- `custom` es la rama estable de este fork.
- Crea `feature/<slug>` desde `custom` y abre su Pull Request hacia `custom`.
- Para sincronizar cambios oficiales, sigue el flujo de `README.md`: actualiza `main` desde `upstream/main`, crea `sync/<slug>` desde `main` y abre la PR hacia `custom`.
- Las contribuciones al proyecto oficial deben partir de `main` y seguir [`CONTRIBUTING.md`](CONTRIBUTING.md), incluidas sus reglas de destino y revisión.

## Estructura del proyecto

- `composeApp/src` contiene la aplicación Android y su interfaz Jetpack Compose.
- `shared/src/commonMain/kotlin` contiene código Kotlin Multiplatform compartido.
- `networking` contiene el módulo de red compartido.
- `iosApp/iosApp` contiene la aplicación iOS en SwiftUI.
- `webhookRelay` contiene el servicio JVM de entrada para webhooks y su outbox.
- Los módulos Gradle incluidos son `:composeApp`, `:shared`, `:networking`, `:fcmPrototype` y `:webhookRelay`.

## OpenSpec

El proyecto usa el esquema `spec-driven`, configurado en `openspec/config.yaml`. Para cambios no triviales:

1. Crea un cambio con `openspec new change "<nombre-kebab-case>"`.
2. Consulta `openspec status --change "<nombre>"` y completa sus artefactos requeridos antes de implementar.
3. Implementa las tareas en orden con `openspec instructions apply --change "<nombre>"`; marca una tarea completa solo cuando su criterio esté satisfecho.
4. Revisa y valida la implementación antes de archivar el cambio con el flujo de OpenSpec.

Los artefactos OpenSpec se escriben en español. Conserva los títulos estructurales y las palabras clave `SHALL`/`MUST` en inglés cuando el esquema las requiera.

## Validación Android

`.github/workflows/android.yml` ejecuta CI en `main`, `master` y `custom`, en PR dirigidas a esas ramas y manualmente. El filtro por rutas cubre `composeApp`, `shared`, `networking`, `webhookRelay`, `gradle/`, los archivos Gradle de raíz y el propio workflow. Una PR fuera de esos filtros mantiene el job `Android Status Check` y muestra que el build se omitió intencionalmente.

Para reproducir el conjunto de checks de cambios compartidos o de build:

```bash
./gradlew spotlessCheck lintDebug :webhookRelay:test :shared:testAndroidHostTest :networking:testAndroidHostTest :composeApp:testDebugUnitTest :composeApp:assembleDebug --continue
```

Para cambios únicamente en `composeApp`, el workflow ejecuta:

```bash
./gradlew :composeApp:spotlessCheck :composeApp:lintDebug :composeApp:testDebugUnitTest :composeApp:assembleDebug --continue
```

La CI usa JDK 21 y construye el APK Debug. No requiere secretos de firma de releases ni permisos de escritura al repositorio.
