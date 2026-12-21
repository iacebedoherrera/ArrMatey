# Design

## Context

Véase `proposal.md` y los requisitos de `specs/localized-metadata/spec.md`. `SeerrClient` ya cubre búsqueda, Discover, géneros, detalles y temporadas, pero no envía `language`. `SeerrInstanceRepository` almacena detalles por `tmdbId` y las temporadas no tienen caché. El cliente y la composición de detalles son código KMP compartido; `AppLanguage` solo selecciona textos propios de la interfaz y la certificación actual usa el país del locale del dispositivo.

La respuesta de Seerr no identifica el idioma del campo `overview` y puede incluir una sinopsis inglesa como fallback. AM-07 documenta esta limitación y recomienda mantener Seerr como proveedor principal.

## Goals / Non-Goals

**Goals:**

- Propagar el locale derivado del idioma de interfaz a las consultas Seerr que devuelven títulos, sinopsis, géneros y episodios.
- Evitar que una respuesta de otra identidad, tipo, temporada o locale se use como caché.
- Mantener los fallbacks actuales entre Seerr, Arr y el servidor multimedia y no afirmar un idioma que la respuesta no acredita.

**Non-Goals:**

- Añadir una preferencia de idioma de metadatos o cambiar el idioma de la interfaz.
- Añadir consultas directas a TMDB, una credencial nueva, una caché persistente o traducción automática.
- Escribir nombres, archivos o metadatos en Radarr o Sonarr.

## Decisions

### Idioma de interfaz y locale

Leer el valor de `AppLanguageLocalization.currentLanguage`, actualizado al cargar y cambiar el ajuste de interfaz. Resolver `SpanishEs` a `es-ES` y `English` a `en-US`. Para `System`, usar el locale del sistema solo para escoger entre los recursos de interfaz disponibles: español cuando el idioma del sistema sea `es`, e inglés en los demás casos. Cada llamada Seerr evalúa la preferencia actual, por lo que cambiar el ajuste también cambia el locale de futuras consultas y la clave de caché.

No se crea una preferencia independiente de idioma de metadatos: la selección de Ajustes es la fuente de verdad. El locale de presentación no se combina con los filtros `originalLanguage`. La región usada para certificados sigue siendo el país del dispositivo y no deriva del idioma de interfaz.

### Identidad y duración de caché

Representar las claves como `(mediaType, tmdbId, locale)` para detalles y `(tvTmdbId, seasonNumber, locale)` para temporadas. La instancia Seerr queda implícita porque cada `SeerrInstanceRepository` pertenece a una instancia. El locale se resuelve desde el idioma de interfaz al hacer cada petición, no al crear el repositorio. Guardar la hora de obtención junto a la respuesta, mantener los datos solo en memoria y considerar válidos detalles y temporadas durante 24 horas. Una entrada caducada no se sirve como fallback; un error de red conserva una entrada fresca que coincida exactamente con la clave.

Esta opción conserva el patrón `StateFlow`/`NetworkResult`, evita Room y su migración, y permite usar datos recientes durante interrupciones. Una caché por ID numérico se descarta porque puede mezclar idioma, tipo de medio o temporadas.

### Fallback y procedencia

Conservar los campos originales de Seerr y la composición existente con Arr y servidores multimedia. Usar títulos originales o datos locales cuando el campo de Seerr falte. No inferir el idioma de `overview` desde el locale solicitado ni desde `originalLanguage`, y no mostrar una etiqueta de idioma para ese campo mientras Seerr no proporcione procedencia. No se incorpora TMDB directo: exigiría otra credencial, contrato y obligaciones de atribución sin resolver el fallback silencioso de Seerr.

### Cobertura de pruebas

Usar el cliente HTTP simulado compartido para verificar que los query parameters cambian entre Español (España) y English según Ajustes, junto con la resolución de System. Añadir pruebas del repositorio con claves/tiempos controlados para cambio de locale, tipo, temporada, timeout y ausencia de red. Incluir una respuesta de Seerr con `overview` no vacío y procedencia desconocida para asegurar que la UI no lo anuncia como español.

## Risks / Trade-offs

- [Versión de Seerr incompatible con el locale seleccionado] → Los contratos publicados admiten `language`, pero las versiones autohospedadas pueden variar. Cubrir la solicitud con pruebas de contrato y conservar los fallbacks existentes; la validación en una instancia real queda pendiente si no hay acceso.
- [Sinopsis en otro idioma servida por Seerr como fallback] → Mantener su idioma como desconocido y no presentarla como traducción del idioma solicitado.
- [Datos sin conexión después de 24 horas] → Caducar metadatos para evitar contenido indefinidamente obsoleto; fuera de la vigencia, conservar datos locales existentes o ausencia explícita.

## Migration Plan

No hay migración persistente: las entradas existentes viven solo en memoria y desaparecen al reiniciar. El cambio puede revertirse junto con el código de caché sin transformar datos de usuario ni servicios externos.
