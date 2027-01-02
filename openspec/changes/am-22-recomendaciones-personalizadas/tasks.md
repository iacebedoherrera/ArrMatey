# Tasks

## 1. Identidad e historial Plex

- [x] 1.1 Modelar y validar la identidad autenticada Plex (`accountID` positivo) y añadir la lectura paginada del historial filtrado; verificar el mapeo JSON y el rechazo de páginas mezcladas con pruebas sintéticas.
- [x] 1.2 Obtener metadatos de los eventos solo desde Plex y formar señales locales acotadas por perfil; verificar aislamiento, deduplicación temporal y ausencia de llamadas a proveedores externos con IDs del historial.

## 2. Consentimiento y motor de ranking

- [x] 2.1 Persistir consentimiento por integración Plex y `accountID`, desactivado por defecto; verificar que cambiar de cuenta no reutiliza la aceptación anterior.
- [x] 2.2 Implementar puntuación por géneros, personas con IDs estables, recencia y calidad; verificar con fixtures sintéticos que perfiles distintos cambian el orden.
- [x] 2.3 Implementar exclusión de vistos, disponibles y solicitados, deduplicación, diversidad, explicaciones y fallback general; verificar cada filtro, el caso sin historial y la latencia local con un catálogo sintético acotado.

## 3. Integración en «Para ti»

- [x] 3.1 Conectar consentimiento, identidad, historial y catálogo general al estado de Discover; verificar que sin consentimiento ni identidad se usa el fallback y no se lee historial.
- [x] 3.2 Añadir control de consentimiento, procedencia general/personalizada y explicaciones a la UI «Para ti»; verificar navegación a fichas y que retirar consentimiento limpia el estado en memoria.

## 4. Validación integrada y evidencia

- [x] 4.1 Ejecutar los checks Android del módulo compartido indicados en `AGENTS.md` y registrar resultados exactos; identificar por separado cualquier check bloqueado por el entorno.
- [x] 4.2 Revisar el diff y los artefactos OpenSpec con `openspec validate`; verificar que el flujo no envía al proveedor IDs, títulos ni fechas derivados del historial.
- [x] 4.3 Asociar las valoraciones IMDb a candidatos por tipo e ID TMDB; verificar con un fixture que una película y una serie con el mismo ID no comparten la puntuación.

## Evidencia local · 02-01-2027

- `JAVA_HOME=/tmp/ar22-jdk ANDROID_HOME=/tmp/ar22-android-sdk ANDROID_SDK_ROOT=/tmp/ar22-android-sdk ./gradlew spotlessCheck lintDebug :webhookRelay:test :shared:testAndroidHostTest :networking:testAndroidHostTest :composeApp:testDebugUnitTest :composeApp:assembleDebug --continue` — `BUILD SUCCESSFUL in 14m`; 187 tareas (102 ejecutadas, 74 desde caché y 11 actualizadas).
- Reportes XML: 602 tests de `shared`, 6 de `networking`, 52 de `webhookRelay` y 47 de `composeApp`; 707 en total, sin fallos, errores ni omisiones. Incluye `imdbRatingsAreScopedToMediaTypeWhenTmdbIdsOverlap`.
- `npx --yes @fission-ai/openspec validate --changes am-22-recomendaciones-personalizadas` — 1 passed, 0 failed.
- `python3 scripts/validate_localization_catalogs.py` — catálogos base y `es` válidos; aviso existente de 27 definiciones duplicadas en el catálogo base.
- `git diff --check` — correcto.

## Workflow follow-up

- Archivar el cambio OpenSpec una vez satisfechos los checks y registrados los resultados.
- Mantener y actualizar la PR existente #40 hacia `custom`; fusionarla solo después de comprobar criterios y checks.
- Registrar commit, PR, evidencia y límites verificados en AR-22; mover Jira a `Listo` solo si no queda bloqueo ni decisión pendiente.
