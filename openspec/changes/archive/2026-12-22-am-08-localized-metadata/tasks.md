# Tasks

## 1. Locale de presentación en Seerr

- [x] 1.1 Resolver el locale nativo del sistema en formatos con guion y guion bajo; comprobar con pruebas el mapeo de `System`, `SpanishEs` y `English`.
- [x] 1.2 Publicar los cambios del locale efectivo; propagarlo por rutas donde `language` sea locale de presentación y no enviarlo a listas populares donde Seerr lo interpreta como `originalLanguage`; comprobar contratos y rutas con MockEngine.
- [x] 1.3 Resolver `System` desde el locale nativo de Android y `NSLocale.preferredLanguages` en iOS, también después de usar un idioma explícito de MOKO; confirmar el comportamiento en dispositivo Android.

## 2. Caché y fallback

- [x] 2.1 Mantener claves de caché por tipo, ID TMDB y locale, invalidar al cambiar locale y hacer reactivas las observaciones abiertas; cubrir identidad, idioma y cambio de preferencia con pruebas de repositorio.
- [x] 2.2 Volver a cargar géneros y las cinco categorías de Discover al cambiar el locale, sin cambiar las preferencias visibles; confirmar la recarga en dispositivo.
- [x] 2.3 Mantener visible toda categoría habilitada mientras carga, ante fallo inicial y cuando una respuesta válida no trae resultados; mostrar carga, reintento o estado vacío según corresponda y confirmar las categorías en dispositivo.
- [x] 2.4 Mantener una entrada fresca de la misma clave ante timeout o falta de red y descartar entradas caducadas; cubrir caché fresca, locale, temporada y caducidad con pruebas del repositorio.
- [x] 2.5 Conservar fallback para campos ausentes, no atribuir un idioma a `overview` sin procedencia y no escribir metadatos en Arr; revisar el fallback por campo y el flujo de solo lectura.

## 3. Validación de integración

- [x] 3.1 Ejecutar las comprobaciones Android para código compartido indicadas en `AGENTS.md` y corregir cualquier fallo; registrar comandos y resultados.
- [x] 3.2 Intentar la validación OpenSpec estricta, revisar el diff y documentar las limitaciones cuando la CLI no esté disponible; registrar la aceptación funcional en dispositivo.

## Estado de validación

- `openspec` no está disponible en `PATH`; se intentó consultar el cambio con la CLI y no fue posible ejecutar la validación estricta. El spec delta se integró manualmente en la especificación vigente.
- `git diff --check` y `git diff --cached --check`: correctos después del archivado.
- CI [51064117268](https://github.com/iacebedoherrera/ArrMatey/actions/runs/51064117268): pasó detección de cambios, lint, pruebas y compilación del APK Debug en el commit `888df1f`.
- Las pruebas no se ejecutaron localmente; la suite de Gradle se ejecutó en GitHub Actions.
- La persona usuaria confirmó que en su móvil el idioma del sistema en español muestra las traducciones y que las secciones de Discover vuelven a estar pobladas.

## Workflow follow-up

- El cambio se archiva manualmente; la validación estricta de OpenSpec queda limitada por la ausencia de su CLI en este entorno.
- Al mergear la PR, mover AR-8 a Hecho en Jira.
