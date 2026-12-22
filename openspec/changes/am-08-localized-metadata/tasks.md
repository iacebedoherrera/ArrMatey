# Tasks

## 1. Locale de presentación en Seerr

- [ ] 1.1 Resolver el locale desde el ajuste de idioma de interfaz y añadirlo a las llamadas Seerr de búsqueda, Discover, géneros, películas, series y temporadas; comprobar con MockEngine los valores para Español (España) y English, y con una prueba de mapeo el caso System.
- [ ] 1.2 Propagar el locale por los repositorios y casos de uso compartidos hasta los resultados y episodios; verificarlo con pruebas KMP de consulta.

## 2. Caché y fallback

- [ ] 2.1 Sustituir la clave numérica de detalles por claves de tipo, ID TMDB y locale, y añadir caché de temporada con hora de obtención; demostrar que cambio de tipo, locale o temporada no reutiliza otra entrada y que la caducidad de 24 horas se aplica.
- [ ] 2.2 Mantener una entrada fresca de la misma clave ante timeout o falta de red y descartar entradas caducadas; cubrir ambos casos con pruebas del repositorio.
- [ ] 2.3 Verificar con fixtures la ausencia de traducción y el `overview` de Seerr sin procedencia lingüística; comprobar fallback a datos originales/locales, ausencia de etiqueta española y que no se invoca ninguna escritura de metadatos en Arr.

## 3. Validación de integración

- [ ] 3.1 Ejecutar las comprobaciones Android para código compartido indicadas en `AGENTS.md` y corregir cualquier fallo; registrar comandos y resultados.
- [x] 3.2 Validar el cambio OpenSpec en modo estricto y revisar el diff completo; dejar documentada la limitación si no puede verificarse una instancia Seerr real o la captura funcional en el dispositivo.

## Estado de validación

- `openspec validate am-08-localized-metadata --strict`: correcto.
- `git diff --check`: correcto para los archivos versionados modificados.
- `./gradlew :shared:testAndroidHostTest`: bloqueado antes de iniciar Gradle; el entorno no tiene `JAVA_HOME` configurado ni `java` en `PATH`.
- Quedan pendientes los checks Android completos, la validación contra una instancia Seerr real y las capturas funcionales en dispositivo. No se marcan como satisfechos los criterios que requieren ejecutar esos checks o demostrar la aceptación manual.

## Workflow follow-up

- Archivar el cambio OpenSpec después de que las tareas verificables estén completas.
- Mantener AR-8 en Jira y Notion en revisión hasta demostrar también la validación real de Seerr y las capturas requeridas.
