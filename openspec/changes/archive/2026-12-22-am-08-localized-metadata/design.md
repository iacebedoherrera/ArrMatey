# Design

## Context

Véase `proposal.md` y los requisitos de `specs/localized-metadata/spec.md`. `SeerrClient` ya cubre búsqueda, Discover, géneros, detalles y temporadas, pero no envía `language`. `SeerrInstanceRepository` almacena detalles por `tmdbId` y las temporadas no tienen caché. El cliente y la composición de detalles son código KMP compartido; `AppLanguage` solo selecciona textos propios de la interfaz y la certificación actual usa el país del locale del dispositivo.

La respuesta de Seerr no identifica el idioma del campo `overview` y puede incluir una sinopsis inglesa como fallback. AM-07 documenta esta limitación y recomienda mantener Seerr como proveedor principal.

## Goals / Non-Goals

**Goals:**

- Propagar el locale derivado del idioma de interfaz a las consultas Seerr que usan `language` como locale de presentación, como tendencias, próximas películas y próximas series.
- No enviar el locale de presentación como `language` a las rutas generales de películas y series de Discover: Seerr lo interpreta como filtro de idioma original y puede devolver listas vacías.
- Evitar que una respuesta de otra identidad, tipo, temporada o locale se use como caché.
- Mantener los fallbacks actuales entre Seerr, Arr y el servidor multimedia y no afirmar un idioma que la respuesta no acredita.

**Non-Goals:**

- Añadir una preferencia de idioma de metadatos o cambiar el idioma de la interfaz.
- Añadir consultas directas a TMDB, una credencial nueva, una caché persistente o traducción automática.
- Escribir nombres, archivos o metadatos en Radarr o Sonarr.

## Decisions

### Idioma de interfaz y locale

Leer el valor de `AppLanguageLocalization.currentLanguage`, actualizado al cargar y cambiar el ajuste de interfaz. Resolver `SpanishEs` a `es-ES` y `English` a `en-US`. Para `System`, usar el locale nativo de la configuración de recursos Android (el mismo que usa la interfaz) o `NSLocale.preferredLanguages` en iOS, no el locale activo de MOKO, que puede representar un idioma personalizado de la app. Usar español cuando el idioma del sistema sea `es`, e inglés en los demás casos. Normalizar tanto etiquetas con guion como con guion bajo antes de comparar el idioma base. Publicar el locale efectivo como un `StateFlow` para que repositorios y pantallas activas reaccionen al cambio.

No se crea una preferencia independiente de idioma de metadatos: la selección de Ajustes es la fuente de verdad. El locale de presentación no se combina con los filtros `originalLanguage`. La región usada para certificados sigue siendo el país del dispositivo y no deriva del idioma de interfaz.

### Identidad y duración de caché

Representar las claves como `(mediaType, tmdbId, locale)` para detalles y `(tvTmdbId, seasonNumber, locale)` para temporadas. La instancia Seerr queda implícita porque cada `SeerrInstanceRepository` pertenece a una instancia. El locale se resuelve desde el idioma de interfaz al hacer cada petición, no al crear el repositorio. Guardar la hora de obtención junto a la respuesta, mantener los datos solo en memoria y considerar válidos detalles y temporadas durante 24 horas. Una entrada caducada no se sirve como fallback; un error de red conserva una entrada fresca que coincida exactamente con la clave. Cuando cambia el locale, vaciar ambas cachés y hacer que una observación activa de detalle cambie a la clave y petición nuevas.

### Recarga de Discover

El cambio del locale efectivo actualiza los géneros y refresca las fuentes paginadas de tendencias, películas populares, series populares y próximos estrenos. La configuración de categorías visibles permanece intacta. En Discover, toda categoría habilitada conserva su encabezado durante la carga, ante un fallo inicial y cuando la respuesta válida no contiene resultados. Se muestran el progreso, el error con reintento o el estado vacío que corresponda; una categoría no debe desaparecer por carecer de elementos.

Las consultas de películas y series populares no incluyen `language`, ya que Seerr usa ese parámetro como filtro de idioma original en las rutas generales de Discover; esas respuestas usan el locale de la petición de Seerr. Próximas películas y series usan sus rutas `/upcoming`, donde `language` selecciona el locale de presentación sin filtrar el idioma original. Tendencias conserva `language` porque esa ruta lo usa como locale de presentación.

Esta opción conserva el patrón `StateFlow`/`NetworkResult`, evita Room y su migración, y permite usar datos recientes durante interrupciones. Una caché por ID numérico se descarta porque puede mezclar idioma, tipo de medio o temporadas.

### Fallback y procedencia

Conservar los campos originales de Seerr y la composición existente con Arr y servidores multimedia. Usar títulos originales o datos locales cuando el campo de Seerr falte. No inferir el idioma de `overview` desde el locale solicitado ni desde `originalLanguage`, y no mostrar una etiqueta de idioma para ese campo mientras Seerr no proporcione procedencia. No se incorpora TMDB directo: exigiría otra credencial, contrato y obligaciones de atribución sin resolver el fallback silencioso de Seerr.

### Cobertura de pruebas

Usar el cliente HTTP simulado compartido para verificar que los query parameters cambian entre Español (España) y English según Ajustes, junto con la resolución de System en formatos de locale con guion y guion bajo. Añadir pruebas del repositorio con claves/tiempos controlados para cambio de locale, invalidación de caché, tipo, temporada, timeout y ausencia de red. Incluir una respuesta de Seerr con `overview` no vacío y procedencia desconocida para asegurar que la UI no lo anuncia como español. Verificar que cambiar el locale refresca las categorías de Discover y que un error inicial ofrece reintento visible.

## Risks / Trade-offs

- [Versión de Seerr incompatible con el locale seleccionado] → Los contratos publicados admiten `language`, pero las versiones autohospedadas pueden variar. Cubrir la solicitud con pruebas de contrato y conservar los fallbacks existentes; la validación en una instancia real queda pendiente si no hay acceso.
- [Sinopsis en otro idioma servida por Seerr como fallback] → Mantener su idioma como desconocido y no presentarla como traducción del idioma solicitado.
- [Datos sin conexión después de 24 horas] → Caducar metadatos para evitar contenido indefinidamente obsoleto; fuera de la vigencia, conservar datos locales existentes o ausencia explícita.

## Migration Plan

No hay migración persistente: las entradas existentes viven solo en memoria y desaparecen al reiniciar. El cambio puede revertirse junto con el código de caché sin transformar datos de usuario ni servicios externos.
