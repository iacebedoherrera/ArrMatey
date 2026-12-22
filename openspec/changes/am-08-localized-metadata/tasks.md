# Tasks

## 1. Locale de presentación en Seerr

- [ ] 1.1 Resolver el locale nativo del sistema en formatos con guion y guion bajo; comprobar con pruebas el mapeo de `System`, `SpanishEs` y `English`.
- [ ] 1.2 Publicar los cambios del locale efectivo; propagarlo por rutas donde `language` sea locale de presentación y no enviarlo a listas populares donde Seerr lo interpreta como `originalLanguage`; comprobar contratos y rutas con MockEngine.
- [ ] 1.3 Resolver `System` desde la configuración nativa de recursos Android y `NSLocale.preferredLanguages` en iOS, incluso después de usar un idioma explícito de MOKO.

## 2. Caché y fallback

- [ ] 2.1 Mantener claves de caché por tipo, ID TMDB y locale, añadir invalidación al cambiar locale y hacer reactivas las observaciones abiertas; demostrarlo con pruebas de repositorio.
- [ ] 2.2 Volver a cargar géneros y las cinco categorías de Discover al cambiar el locale, sin cambiar las preferencias visibles; comprobarlo con pruebas de ViewModel.
- [ ] 2.3 Mantener visible toda categoría habilitada mientras carga, ante fallo inicial y cuando una respuesta válida no trae resultados; mostrar carga, reintento o estado vacío según corresponda.
- [ ] 2.4 Mantener una entrada fresca de la misma clave ante timeout o falta de red y descartar entradas caducadas; cubrir ambos casos con pruebas del repositorio.
- [ ] 2.5 Verificar con fixtures la ausencia de traducción y el `overview` de Seerr sin procedencia lingüística; comprobar fallback a datos originales/locales, ausencia de etiqueta española y que no se invoca ninguna escritura de metadatos en Arr.

## 3. Validación de integración

- [ ] 3.1 Ejecutar las comprobaciones Android para código compartido indicadas en `AGENTS.md` y corregir cualquier fallo; registrar comandos y resultados.
- [ ] 3.2 Validar el cambio OpenSpec en modo estricto y revisar el diff completo; dejar documentada la limitación si no puede verificarse una instancia Seerr real o la captura funcional en el dispositivo.

## Estado de validación

- `openspec` no está disponible en `PATH`; los artefactos de esta reapertura se actualizaron manualmente y queda pendiente su validación estricta.
- `git diff --check`: correcto para los archivos versionados modificados.
- No se ejecutaron pruebas ni checks Android en esta sesión.
- Quedan pendientes la validación contra una instancia Seerr real y las capturas funcionales en dispositivo. No se marcan como satisfechos los criterios que requieren esas comprobaciones o la aceptación manual.

## Workflow follow-up

- Archivar el cambio OpenSpec después de que las tareas verificables estén completas.
- Mantener AR-8 en Jira y Notion en curso hasta demostrar también la validación real de Seerr y las capturas requeridas.
