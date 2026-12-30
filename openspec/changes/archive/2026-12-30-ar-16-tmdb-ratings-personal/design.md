# Design

## Context

AR-15 (comentario 10042) mantiene la decisión de usar TMDB/ranking propio, excluye rankings exactos de IMDb y prohíbe contactar o contratar una licencia de IMDb. El usuario confirma en AR-16 (comentario 10101) que TMDB es apropiado para su versión personal no comercial. La documentación oficial consultada indica que la API de TMDB es gratuita para uso no comercial atribuido, requiere una credencial personal, exige el aviso de no afiliación en About/Credits y ofrece `/find/{external_id}` con `external_source=imdb_id`.

El proyecto ya representa puntuación y votos TMDB en sus modelos Arr/Seerr, pero no ofrece una consulta directa y verificable por IMDb ID ni muestra el número de votos y la fecha de captura en la cabecera unificada.

## Goals / Non-Goals

**Goals:** consultar la API oficial de TMDB usando el IMDb ID solo como identificador de entrada; filtrar por movie o TV; omitir resultados inexistentes o ambiguos; mostrar puntuación, votos y fecha de consulta; reutilizar datos durante 24 horas en memoria; permitir guardar y borrar la credencial local; atribuir TMDB en About/Credits.

**Non-Goals:** acceder a IMDb, mostrar sus puntuaciones/votos/rankings, scraping, descargar datasets, almacenamiento histórico o exportación de resultados, uso comercial, contactar a TMDB para una licencia comercial o modificar Radarr/Sonarr.

## Decisions

- **Fuente y autenticación:** llamar únicamente a `https://api.themoviedb.org/3/find/{imdbId}` con `external_source=imdb_id` y el API Read Access Token del usuario en el encabezado Bearer. La clave no se versiona. Si falta, está vacía o la solicitud falla, no se inventan métricas.
- **Identidad y desambiguación:** validar el formato `tt` seguido de dígitos, usar solo `movie_results` para películas o `tv_results` para series y aceptar exactamente un resultado con ID positivo. Cero resultados o más de uno produce ausencia de rating; no se elige por título ni por orden de respuesta.
- **Campos y fecha:** usar `vote_average`, `vote_count` y la fecha de estreno/primera emisión que entregue TMDB. Después de resolver el ID, consultar el endpoint oficial de cambios del medio con una ventana máxima de 14 días. Si devuelve cambios de `vote_average` o `vote_count`, guardar la fecha más reciente observada; si no aparecen esos campos o falla el historial, mostrar `fetchedAt` como fecha local de consulta. No se afirma una fecha de actualización anterior a la ventana disponible.
- **Caché y sincronización:** caché en memoria por tipo e IMDb ID durante 24 horas, invalidada si cambia la credencial. Las llamadas concurrentes se serializan. Al vencer el TTL se repite `/find`; los errores no se guardan como resultados positivos. No se guarda un histórico ni un archivo de ratings.
- **Presentación y fuente:** preferir la respuesta directa TMDB para el elemento actual y usar los votos Arr/Seerr ya disponibles como fallback claramente identificado como TMDB. Retirar las insignias de puntuación IMDb del detalle para mantener fuera del producto los rankings exactos solicitados en AR-15.
- **Credencial:** almacenar localmente el token con el `EncryptionManager` de plataforma ya configurado por la aplicación (Android Keystore / clave de cifrado en Keychain para iOS); no incluirlo en logs, exportes de Jira, OpenSpec o Git. Permitir reemplazarlo y borrarlo desde Integraciones en Android e iOS.
- **Atribución:** reutilizar el recurso oficial TMDB ya incluido por el proyecto en About/Credits y mostrar literalmente: “This product uses the TMDB API but is not endorsed or certified by TMDB.”

## Risks / Trade-offs

- La API requiere que el usuario consiga su propio token; sin él, la consulta nueva queda ausente y continúan disponibles solo las métricas TMDB ya provistas por Arr/Seerr.
- La caché temporal puede mostrar un valor hasta 24 horas anterior; el vencimiento fuerza una nueva consulta y `fetchedAt` deja visible cuándo se obtuvo el dato.
- El `/find` de TMDB puede asociar un identificador con más de una clase de medio; el filtrado por tipo evita mezclar película y serie, y los duplicados dentro del tipo se ocultan.
- El historial de cambios solo permite consultar hasta 14 días; cuando TMDB no reporta una modificación de los campos de voto en esa ventana, la app informa la fecha local de consulta.
- El cifrado existente puede devolver el texto original si el cifrado de plataforma falla; ese comportamiento es propio del `EncryptionManager` compartido del proyecto. La credencial no se escribe en archivos del proyecto.

## Validation

Pruebas con un cliente TMDB simulado cubren un ID conocido, coincidencia de tipo, resultado ambiguo, ID inválido, ausencia y expiración/reutilización de caché. La validación del repositorio seguirá el comando de módulos compartidos documentado en `AGENTS.md`.
