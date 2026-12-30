# Design

## Context

El catálogo actual está en `DiscoverViewModel`: usa `SeerrInstanceRepository`, conserva páginas en `PagingController` y filtra en memoria por género, idioma y disponibilidad. Seerr ofrece `/discover/movies` y `/discover/tv` como proxy de TMDB con parámetros de género, fechas, orden y votos; la pantalla de categoría ya usa una cuadrícula/lista y el proyecto incluye `tmdb.svg`. Véanse `proposal.md` y `specs/discovery-catalog/spec.md` para el alcance y el contrato.

## Goals / Non-Goals

**Goals:**
- Mantener una única integración autenticada mediante las instancias Seerr existentes.
- Enviar a Seerr los filtros que admite TMDB y conservar los ya aplicados localmente para todas las categorías.
- Mostrar estados localizados y resultados en caché de sesión cuando una petición de la misma consulta falle.
- Añadir la atribución de TMDB usando el recurso de imagen existente.

**Non-Goals:**
- Añadir credenciales TMDB, un cliente HTTP nuevo o almacenamiento persistente.
- Integrar listas oficiales IMDb, recomendaciones personalizadas o listas configurables por usuario.
- Cambiar la navegación o el diseño general de Descubrir.

## Decisions

### Consultar TMDB a través de Seerr

El cliente Seerr recibirá una consulta tipada con página, género, año, orden y mínimo de votos. Para año, género y orden usará los parámetros que Seerr reenvía al proxy TMDB; las películas usarán `primaryReleaseDateGte/Lte` y las series `firstAirDateGte/Lte`. Las rutas generales de descubrimiento omitirán `language`, que Seerr usa como idioma de presentación; el filtro de idioma original seguirá aplicándose en memoria a los resultados cargados. Las rutas de tendencias y estrenos conservarán su contrato actual y los filtros se validarán también sobre los resultados cargados.

Se prefiere este proxy a llamar TMDB desde el móvil: ArrMatey ya autentica y configura Seerr por instancia, la API documenta esos parámetros y no hace falta distribuir otra credencial.

### Usar el filtro de valoración para la lista de mejor valoradas

La opción «Valoración» de cada lista de películas o series consultará descubrimiento ordenado por `vote_average.desc`, con `vote_count.gte=100`. El resultado acumulado se ordenará por puntuación descendente, votos descendentes e ID TMDB ascendente para que los empates no cambien entre recargas. El mínimo de 100 votos es una decisión de producto explícita para excluir puntuaciones con poca muestra.

Se prefiere este enfoque a duplicar categorías que ya existen: películas populares y series populares conservan sus secciones y ofrecen «Valoración» como otra lista dentro de su filtro.

### Mantener caché de sesión y no exceder el límite de páginas

`PagingController` seguirá siendo el almacén de páginas de la sesión. Una recarga conservará los datos anteriores mientras consulta; si falla, mantendrá esos datos y marcará el error como de red cuando corresponda. Al cambiar una consulta, la UI aplicará los filtros a lo que haya en caché mientras vuelve a cargar. El estado final diferenciará carga inicial fallida, lista vacía y falta de red con o sin datos previos.

El repositorio permitirá pedir otra página solo si la respuesta indica que existe y la página actual es menor que 500. Esto conserva la página final permitida y evita que una petición inválida a 501 se convierta en el estado de error habitual.

Se elige caché de sesión porque las páginas ya se mantienen en el controlador actual y el ticket no pide persistencia tras cerrar la app; añadir una base de datos de respuestas requeriría política de caducidad e invalidación por instancia/consulta.

### Presentar fuente y aviso de atribución

La pantalla de categoría mostrará «TMDB» como procedencia. `AboutCard` reutilizará `tmdb.svg` e incluirá el aviso de que la app usa la API sin aval ni certificación de TMDB, con la frase de atribución oficial junto a su traducción española.

## Risks / Trade-offs

- **El año depende de que la fecha exista y tenga formato válido** → excluir resultados sin fecha del filtro anual y cubrir ambos campos de fecha con pruebas.
- **Tendencias y estrenos usan rutas que no aceptan todos los filtros de descubrimiento** → conservar esas rutas y aplicar año/género al contenido cargado; popularidad y valoración usarán consultas filtradas en servidor.
- **La caché solo dura mientras vive el ViewModel** → indicarlo mediante el estado offline y no afirmar disponibilidad sin red tras reiniciar la app.
- **La API limita las páginas a 500** → probar 499→500 y confirmar que no se pide 501.

## Migration Plan

No hay migraciones ni cambios de configuración. Implementar los parámetros y estados en `shared`, conectar los controles/atribución en `composeApp`, ejecutar las pruebas de filtros/paginación y los checks Android del módulo compartido. El rollback consiste en revertir la PR; no deja datos persistentes que migrar.
